package net.tayebi.ebankbot.telegram;

import net.tayebi.ebankbot.mcp.CreditMcpGateway;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CreditFlow {
    enum Step { ASK_AMOUNT, ASK_DURATION, CONFIRM }

    static class Draft {
        Step step = Step.ASK_AMOUNT;
        double amount; int months;
        Instant lastActivity = Instant.now();
    }

    private static final Duration TIMEOUT = Duration.ofMinutes(10);
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:[.,]\\d+)?");
    private static final Set<String> YES = Set.of("oui", "yes", "o", "confirmer", "ok");

    private final Map<Long, Draft> drafts = new ConcurrentHashMap<>();
    private final CreditApiClient api;
    private final CreditMcpGateway mcp;

    public CreditFlow(CreditApiClient api, CreditMcpGateway mcp) {
        this.api = api; this.mcp = mcp;
    }

    /** Retourne la réponse à envoyer, ou null si ce message n'est pas pour ce flux (→ on passe au LLM). */
    public String handle(Long chatId, String text) {
        String t = text.trim();
        String low = t.toLowerCase();

        // ---------- commandes ----------
        if (low.equals("/start") || low.equals("/help")) {
            return "Bienvenue sur E-Bank.\n/link CODE : associer mon compte\n/credit : déposer une demande de crédit\n"
                    + "/mes_demandes : suivre mes demandes\n/cancel : annuler";
        }
        if (low.startsWith("/link")) return link(chatId, t);
        if (low.equals("/cancel")) {
            drafts.remove(chatId);
            return "Annulé. Aucune demande n'a été enregistrée.";
        }
        if (low.equals("/mes_demandes")) return myRequests(chatId);
        if (low.equals("/credit")) {
            if (api.findLink(chatId) == null)
                return "Votre compte Telegram n'est pas associé. Générez un code dans l'application web (menu Telegram) puis envoyez /link CODE.";
            drafts.put(chatId, new Draft());
            return "Quel est le montant du crédit souhaité ?";
        }

        // ---------- conversation en cours ? ----------
        Draft d = drafts.get(chatId);
        if (d == null) return null;
        if (Duration.between(d.lastActivity, Instant.now()).compareTo(TIMEOUT) > 0) {
            drafts.remove(chatId);
            return "Cette demande a expiré (aucune demande enregistrée). Tapez /credit pour recommencer.";
        }
        d.lastActivity = Instant.now();

        switch (d.step) {
            case ASK_AMOUNT -> {
                Double v = number(t);
                if (v == null || v <= 0) return "Merci d'indiquer un montant valide (ex : 50000).";
                d.amount = v; d.step = Step.ASK_DURATION;
                return "Sur combien de mois ?";
            }
            case ASK_DURATION -> {
                Double v = number(t);
                if (v == null || v < 1 || v > 360) return "Merci d'indiquer une durée en mois entre 1 et 360.";
                d.months = v.intValue(); d.step = Step.CONFIRM;
                return String.format("Récapitulatif :\n• Montant : %.2f\n• Durée : %d mois\n\nConfirmez-vous le dépôt ? Répondez « oui » pour confirmer, « non » pour annuler.",
                        d.amount, d.months);
            }
            case CONFIRM -> {
                if (!YES.contains(low)) {
                    drafts.remove(chatId);
                    return "D'accord, demande annulée. Aucune demande n'a été enregistrée.";
                }
                return submit(chatId, d);
            }
        }
        return null;
    }

    private String submit(Long chatId, Draft d) {
        try {
            CreditApiClient.Link link = api.findLink(chatId);
            if (link == null) { drafts.remove(chatId); return "Compte non associé."; }
            // l'identité vient de la table de liaison (jamais du LLM, jamais du texte du client)
            String ref = mcp.submit(link.ownerSub(), link.ownerName(), d.amount, d.months);
            drafts.remove(chatId);
            return "Votre demande est enregistrée. Référence : " + ref + " (statut : En attente).";
        } catch (Exception e) {
            // Le brouillon est conservé : le client peut redire « oui » plus tard
            return "Le service de crédit est momentanément indisponible. Votre demande n'a pas été enregistrée. Réessayez dans quelques instants.";
        }
    }

    private String link(Long chatId, String text) {
        String[] parts = text.split("\\s+");
        if (parts.length < 2) return "Utilisation : /link CODE (code à 6 chiffres généré dans l'application web)";
        try {
            String name = api.link(parts[1], chatId);
            return "Compte associé à " + name + ". Vous pouvez maintenant taper /credit.";
        } catch (Exception e) {
            return "Code invalide ou expiré. Générez-en un nouveau dans l'application web.";
        }
    }

    private String myRequests(Long chatId) {
        CreditApiClient.Link link = api.findLink(chatId);
        if (link == null) return "Compte non associé. Utilisez /link CODE.";
        try {
            JsonNode list = mcp.myRequests(link.ownerSub());
            if (!list.isArray() || list.isEmpty()) return "Vous n'avez aucune demande.";
            StringBuilder sb = new StringBuilder("Vos demandes :\n");
            for (JsonNode r : list)
                sb.append("• ").append(r.get("reference").asString()).append(" — ")
                        .append(r.get("amount").asDouble()).append(" sur ")
                        .append(r.get("durationMonths").asInt()).append(" mois — ")
                        .append(r.get("status").asString()).append("\n");
            return sb.toString();
        } catch (Exception e) {
            return "Le service est momentanément indisponible. Réessayez plus tard.";
        }
    }

    private Double number(String s) {
        Matcher m = NUMBER.matcher(s);
        return m.find() ? Double.parseDouble(m.group().replace(',', '.')) : null;
    }
}