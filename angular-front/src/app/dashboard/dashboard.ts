import { Component, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreditApi } from '../services/credit-api';

interface Stats {
  pending: number;
  accepted: number;
  refused: number;
  avgDecisionSeconds: number;
}

type Preset = 'today' | '7d' | '30d' | 'all';

const RADIUS = 70;
const CIRCUMFERENCE = 2 * Math.PI * RADIUS;

@Component({
  selector: 'app-dashboard',
  imports: [FormsModule, DecimalPipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private api = inject(CreditApi);

  readonly radius = RADIUS;
  readonly circumference = CIRCUMFERENCE;

  stats = signal<Stats | null>(null);
  loading = signal(false);
  error = signal('');
  activePreset = signal<Preset | null>('all');

  from = '';
  to = '';

  total = computed(() => {
    const s = this.stats();
    return s ? s.pending + s.accepted + s.refused : 0;
  });

  decided = computed(() => {
    const s = this.stats();
    return s ? s.accepted + s.refused : 0;
  });

  acceptanceRate = computed(() => {
    const s = this.stats();
    const d = this.decided();
    return s && d ? Math.round((s.accepted / d) * 100) : 0;
  });

  share = computed(() => {
    const s = this.stats();
    const t = this.total();
    const pct = (n: number) => (t ? Math.round((n / t) * 100) : 0);
    return {
      pending: pct(s?.pending ?? 0),
      accepted: pct(s?.accepted ?? 0),
      refused: pct(s?.refused ?? 0),
    };
  });

  /** Longueurs d'arc de l'anneau : acceptées, refusées, en attente. */
  arcs = computed(() => {
    const s = this.stats();
    const t = this.total();
    if (!s || !t) return { accepted: 0, refused: 0, pending: 0, offsetRefused: 0, offsetPending: 0 };
    const c = CIRCUMFERENCE;
    const acc = (s.accepted / t) * c;
    const ref = (s.refused / t) * c;
    const pen = (s.pending / t) * c;
    return {
      accepted: acc,
      refused: ref,
      pending: pen,
      offsetRefused: -acc,
      offsetPending: -(acc + ref),
    };
  });

  constructor() {
    this.applyPreset('all');
  }

  applyPreset(p: Preset) {
    this.activePreset.set(p);
    const today = new Date();
    if (p === 'all') {
      this.from = '';
      this.to = '';
    } else {
      const days = p === 'today' ? 0 : p === '7d' ? 6 : 29;
      const start = new Date(today);
      start.setDate(today.getDate() - days);
      this.from = this.toInputDate(start);
      this.to = this.toInputDate(today);
    }
    this.load();
  }

  onDateChange() {
    this.activePreset.set(null);
  }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.stats(this.from || undefined, this.to || undefined).subscribe({
      next: d => {
        this.stats.set(d);
        this.loading.set(false);
      },
      error: e => {
        this.loading.set(false);
        this.error.set(
          e.status === 401 ? 'Session expirée, reconnectez-vous.'
            : e.status === 403 ? 'Accès réservé aux conseillers.'
              : 'Impossible de charger les statistiques (erreur ' + e.status + ').'
        );
      },
    });
  }

  fmt(sec: number): string {
    if (!sec) return '—';
    return sec < 60 ? Math.round(sec) + ' s'
      : sec < 3600 ? Math.round(sec / 60) + ' min'
        : (sec / 3600).toFixed(1) + ' h';
  }

  private toInputDate(d: Date): string {
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
  }
}
