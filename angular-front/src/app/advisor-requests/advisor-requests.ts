import { Component, computed, inject, signal } from '@angular/core';
import { DecimalPipe, LowerCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreditApi } from '../services/credit-api';

type StatusFilter = 'ALL' | 'PENDING' | 'ACCEPTED' | 'REFUSED';

@Component({
  selector: 'app-advisor-requests',
  imports: [FormsModule, DecimalPipe, LowerCasePipe],
  templateUrl: './advisor-requests.html',
  styleUrl: './advisor-requests.css',
})
export class AdvisorRequests {
  private api = inject(CreditApi);

  items = signal<any[]>([]);
  loading = signal(false);
  error = signal('');
  busyRef = signal<string | null>(null);
  filter = signal<StatusFilter>('ALL');
  query = signal('');
  reasons: Record<string, string> = {};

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
    const q = this.query().trim().toLowerCase();
    return this.items().filter(r =>
      (f === 'ALL' || r.status === f) &&
      (!q || [r.reference, r.ownerName, r.channel].some(v => String(v ?? '').toLowerCase().includes(q)))
    );
  });

  constructor() { this.load(); }

  load() {
    this.loading.set(true);
    this.api.all().subscribe({
      next: d => { this.items.set(d); this.loading.set(false); },
      error: e => {
        this.loading.set(false);
        this.error.set(e.status === 403 ? 'Accès réservé aux conseillers.' : 'Impossible de charger les demandes (erreur ' + e.status + ').');
      },
    });
  }

  decide(ref: string, ok: boolean) {
    this.busyRef.set(ref);
    this.api.decide(ref, ok, this.reasons[ref] ?? '').subscribe({
      next: () => {
        this.error.set('');
        this.busyRef.set(null);
        this.load();
      },
      error: e => {
        this.busyRef.set(null);
        this.error.set(e.error?.message ?? 'Erreur ' + e.status);
      },
    });
  }

  initials(name: string): string {
    return (name ?? '?').split(/\s+/).filter(Boolean).slice(0, 2).map(p => p[0].toUpperCase()).join('') || '?';
  }

  statusLabel(s: string): string {
    return s === 'PENDING' ? 'En attente' : s === 'ACCEPTED' ? 'Acceptée' : s === 'REFUSED' ? 'Refusée' : s;
  }
}
