
package net.tayebi.ebankbot.discord;

import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.tayebi.ebankbot.controllers.EbankAIAgent;

@DiscordController
public class DiscordBot {

    private final EbankAIAgent ebankAiAgent;

    public DiscordBot(EbankAIAgent ebankAiAgent) {
        this.ebankAiAgent = ebankAiAgent;
    }

    @DiscordMapping
    private void perform(MessageReceivedEvent event) {

        // Ignorer les messages envoyés par les bots
        if (event.getAuthor().isBot()) return;

        // Récupérer le message
        String query = event.getMessage().getContentRaw();

        // Récupérer l'identifiant du salon Discord
        Long chatId = event.getChannel().getIdLong();

        // Envoyer la question à l'assistant IA
        String response = ebankAiAgent.chatDiscord(chatId, query);

        // Envoyer la réponse sur Discord
        event.getChannel().sendMessage(response).queue();
    }
}
