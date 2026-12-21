import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-my-requests',
  imports: [DatePipe],
  template: `
  <div class="p-3">
    <h3>Mes demandes</h3>
    <table class="table">
      <thead><tr><th>Référence</th><th>Montant</th><th>Durée</th><th>Canal</th><th>Statut</th><th>Motif</th><th>Dépôt</th></tr></thead>
      <tbody>
      @for (r of items(); track r.reference) {
        <tr><td>{{r.reference}}</td><td>{{r.amount}}</td><td>{{r.durationMonths}} m</td><td>{{r.channel}}</td>
            <td><span class="badge" [class]="r.status=='ACCEPTED'?'bg-success':r.status=='REFUSED'?'bg-danger':'bg-warning text-dark'">{{r.status}}</span></td>
            <td>{{r.decisionReason}}</td><td>{{r.createdAt | date:'short'}}</td></tr>
      }
      </tbody>
    </table>
  </div>`,
})
export class MyRequests {
  items = signal<any[]>([]);
  constructor() { inject(CreditApi).mine().subscribe(d => this.items.set(d)); }
}
