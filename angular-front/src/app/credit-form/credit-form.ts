import { Component, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-credit-form',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './credit-form.html',
  styleUrl: './credit-form.css',
})
export class CreditForm {
  private api = inject(CreditApi);

  amount: number | null = 10000;
  months: number | null = 12;

  readonly quickAmounts = [5000, 10000, 25000, 50000];
  readonly quickDurations = [6, 12, 24, 36, 48, 60];

  confirming = signal(false);
  sending = signal(false);
  reference = signal('');
  error = signal('');

  /** Erreurs de saisie, affichées avant tout appel réseau. */
  amountError = computed(() => {
    const a = this.amount;
    return a === null || isNaN(a) || a <= 0 ? 'Le montant doit être supérieur à 0.' : '';
  });

  monthsError = computed(() => {
    const m = this.months;
    return m === null || !Number.isInteger(m) || m < 1 || m > 360
      ? 'La durée doit être un nombre entier de 1 à 360 mois.' : '';
  });

  valid = computed(() => !this.amountError() && !this.monthsError());

  setAmount(a: number) { this.amount = a; }
  setMonths(m: number) { this.months = m; }

  askConfirm() {
    this.error.set('');
    if (!this.valid()) return;
    this.confirming.set(true);
  }

  send() {
    if (!this.valid() || this.sending()) return;
    this.sending.set(true);
    this.error.set('');
    this.api.create(this.amount!, this.months!).subscribe({
      next: r => {
        this.reference.set(r.reference);
        this.confirming.set(false);
        this.sending.set(false);
      },
      error: e => {
        this.confirming.set(false);
        this.sending.set(false);
        this.error.set(this.messageFor(e));
      },
    });
  }

  /** Remet le formulaire à zéro (le formulaire reste affiché en permanence). */
  newRequest() {
    this.amount = 10000;
    this.months = 12;
    this.reference.set('');
    this.error.set('');
    this.confirming.set(false);
  }

  private messageFor(e: any): string {
    // le backend renvoie { message } (server.error.include-message=always)
    if (e.error?.message) return e.error.message;
    switch (e.status) {
      case 0:   return 'Impossible de joindre le serveur. Vérifiez que la gateway est démarrée.';
      case 400: return 'Demande refusée : vérifiez le montant et la durée.';
      case 401: return 'Session expirée, reconnectez-vous.';
      case 403: return 'Seuls les clients peuvent déposer une demande.';
      case 503: return 'Service temporairement indisponible, réessayez dans quelques instants.';
      default:  return 'Erreur ' + e.status + ' lors du dépôt de la demande.';
    }
  }
}
