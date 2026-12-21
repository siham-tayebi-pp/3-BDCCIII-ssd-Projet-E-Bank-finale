import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-advisor-requests',
  imports: [FormsModule],
  template: `
  <div class="p-3">
    <h3>Demandes de crédit (conseiller)</h3>
    <table class="table align-middle">
      <thead><tr><th>Réf</th><th>Client</th><th>Montant</th><th>Durée</th><th>Canal</th><th>Statut</th><th>Décision</th></tr></thead>
      <tbody>
      @for (r of items(); track r.reference) {
        <tr>
          <td>{{r.reference}}</td><td>{{r.ownerName}}</td><td>{{r.amount}}</td><td>{{r.durationMonths}} m</td>
          <td>{{r.channel}}</td><td>{{r.status}}</td>
          <td>
            @if (r.status=='PENDING') {
              <input class="form-control form-control-sm d-inline w-50" placeholder="Motif" [(ngModel)]="reasons[r.reference]">
              <button class="btn btn-success btn-sm ms-1" (click)="decide(r.reference,true)">Accepter</button>
              <button class="btn btn-danger btn-sm ms-1" (click)="decide(r.reference,false)">Refuser</button>
            } @else { {{r.decisionReason}} (par {{r.decidedBy}}) }
          </td>
        </tr>
      }
      </tbody>
    </table>
    @if (error()) { <div class="text-danger">{{error()}}</div> }
  </div>`,
})
export class AdvisorRequests {
  private api = inject(CreditApi);
  items = signal<any[]>([]); error = signal('');
  reasons: Record<string, string> = {};
  constructor() { this.load(); }
  load() { this.api.all().subscribe(d => this.items.set(d)); }
  decide(ref: string, ok: boolean) {
    this.api.decide(ref, ok, this.reasons[ref] ?? '').subscribe({
      next: () => { this.error.set(''); this.load(); },
      error: e => this.error.set(e.error?.message ?? 'Erreur ' + e.status),
    });
  }
}
