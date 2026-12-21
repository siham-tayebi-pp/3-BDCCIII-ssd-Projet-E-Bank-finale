import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-credit-form',
  imports: [FormsModule],
  template: `
  <div class="p-3" style="max-width:480px">
    <h3>Nouvelle demande de crédit</h3>
    <label class="form-label">Montant</label>
    <input class="form-control mb-2" type="number" [(ngModel)]="amount">
    <label class="form-label">Durée (mois)</label>
    <input class="form-control mb-3" type="number" [(ngModel)]="months">
    @if (!confirming()) {
      <button class="btn btn-primary" (click)="confirming.set(true)">Valider</button>
    } @else {
      <div class="alert alert-warning">
        Confirmer le dépôt de <b>{{amount}}</b> sur <b>{{months}}</b> mois ?
        <button class="btn btn-success btn-sm ms-2" (click)="send()">Confirmer</button>
        <button class="btn btn-secondary btn-sm ms-1" (click)="confirming.set(false)">Annuler</button>
      </div>
    }
    @if (reference()) { <div class="alert alert-success">Demande enregistrée. Référence : <b>{{reference()}}</b></div> }
    @if (error()) { <div class="alert alert-danger">{{error()}}</div> }
  </div>`,
})
export class CreditForm {
  private api = inject(CreditApi);
  amount = 10000; months = 12;
  confirming = signal(false); reference = signal(''); error = signal('');
  send() {
    this.api.create(this.amount, this.months).subscribe({
      next: r => { this.reference.set(r.reference); this.error.set(''); this.confirming.set(false); },
      error: e => { this.error.set('Erreur ' + e.status); this.confirming.set(false); },
    });
  }
}
