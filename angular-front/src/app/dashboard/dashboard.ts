import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-dashboard',
  imports: [FormsModule],
  template: `
  <div class="p-3">
    <h3>Tableau de bord</h3>
    <div class="mb-3">
      Du <input type="date" [(ngModel)]="from"> au <input type="date" [(ngModel)]="to">
      <button class="btn btn-primary btn-sm ms-2" (click)="load()">Filtrer</button>
    </div>
    @if (s()) {
      <div class="row text-center">
        <div class="col"><div class="card p-3"><h2>{{s().pending}}</h2>En attente</div></div>
        <div class="col"><div class="card p-3"><h2>{{s().accepted}}</h2>Acceptées</div></div>
        <div class="col"><div class="card p-3"><h2>{{s().refused}}</h2>Refusées</div></div>
        <div class="col"><div class="card p-3"><h2>{{fmt(s().avgDecisionSeconds)}}</h2>Délai moyen de décision</div></div>
      </div>
    }
  </div>`,
})
export class Dashboard {
  private api = inject(CreditApi);
  s = signal<any>(null);
  from = ''; to = '';
  constructor() { this.load(); }
  load() { this.api.stats(this.from || undefined, this.to || undefined).subscribe(d => this.s.set(d)); }
  fmt(sec: number) { return sec < 60 ? Math.round(sec) + ' s' : sec < 3600 ? Math.round(sec / 60) + ' min' : (sec / 3600).toFixed(1) + ' h'; }
}
