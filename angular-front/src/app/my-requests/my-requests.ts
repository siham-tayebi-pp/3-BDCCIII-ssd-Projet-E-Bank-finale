import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { CreditApi } from '../services/credit-api';

type StatusFilter = 'ALL' | 'PENDING' | 'ACCEPTED' | 'REFUSED';

@Component({
  selector: 'app-my-requests',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './my-requests.html',
  styleUrl: './my-requests.css',
})
export class MyRequests {
  private api = inject(CreditApi);

  items = signal<any[]>([]);
  loading = signal(true);
  error = signal('');
  filter = signal<StatusFilter>('ALL');

  counts = computed(() => {
    const all = this.items();
    return {
      ALL: all.length,
      PENDING: all.filter(r => r.status === 'PENDING').length,
      ACCEPTED: all.filter(r => r.status === 'ACCEPTED').length,
      REFUSED: all.filter(r => r.status === 'REFUSED').length,
    };
  });

  filtered = computed(() => {
    const f = this.filter();
    return f === 'ALL' ? this.items() : this.items().filter(r => r.status === f);
  });

  constructor() { this.load(); }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.mine().subscribe({
      next: d => { this.items.set(d); this.loading.set(false); },
      error: e => {
        this.loading.set(false);
        this.error.set(e.status === 401 ? 'Session expirée, reconnectez-vous.' : 'Impossible de charger vos demandes (erreur ' + e.status + ').');
      },
    });
  }

  statusLabel(s: string): string {
    return s === 'PENDING' ? 'En attente' : s === 'ACCEPTED' ? 'Acceptée' : s === 'REFUSED' ? 'Refusée' : s;
  }

  statusKey(s: string): string {
    return (s ?? '').toLowerCase();
  }
}
