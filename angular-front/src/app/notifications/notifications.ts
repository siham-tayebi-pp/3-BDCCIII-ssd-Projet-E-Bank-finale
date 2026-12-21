import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, LowerCasePipe } from '@angular/common';
import { CreditApi } from '../services/credit-api';

type Kind = 'ACCEPTED' | 'REFUSED' | 'INFO';
type Filter = 'ALL' | 'ACCEPTED' | 'REFUSED';

interface NotifView {
  id: number | string;
  message: string;
  reference: string;
  createdAt: string;
  kind: Kind;
}

interface Group {
  label: string;
  items: NotifView[];
}

@Component({
  selector: 'app-notifications',
  imports: [DatePipe, LowerCasePipe],
  templateUrl: './notifications.html',
  styleUrl: './notifications.css',
})
export class Notifications {
  private api = inject(CreditApi);

  items = signal<NotifView[]>([]);
  loading = signal(false);
  error = signal('');
  filter = signal<Filter>('ALL');

  counts = computed(() => {
    const all = this.items();
    return {
      ALL: all.length,
      ACCEPTED: all.filter(n => n.kind === 'ACCEPTED').length,
      REFUSED: all.filter(n => n.kind === 'REFUSED').length,
    };
  });

  /** Notifications filtrées, regroupées par jour (Aujourd'hui, Hier, date). */
  groups = computed<Group[]>(() => {
    const f = this.filter();
    const list = this.items()
      .filter(n => f === 'ALL' || n.kind === f)
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());

    const map = new Map<string, Group>();
    for (const n of list) {
      const label = this.dayLabel(n.createdAt);
      if (!map.has(label)) map.set(label, { label, items: [] });
      map.get(label)!.items.push(n);
    }
    return [...map.values()];
  });

  constructor() { this.load(); }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.notifications().subscribe({
      next: d => {
        this.items.set((d ?? []).map(n => this.toView(n)));
        this.loading.set(false);
      },
      error: e => {
        this.loading.set(false);
        this.error.set(
          e.status === 401 ? 'Session expirée, reconnectez-vous pour voir vos notifications.'
            : e.status === 403 ? 'Accès réservé aux clients.'
              : 'Impossible de charger les notifications (erreur ' + e.status + ').'
        );
      },
    });
  }

  private toView(n: any): NotifView {
    const msg: string = n.message ?? '';
    const kind: Kind = msg.includes('acceptée') ? 'ACCEPTED'
      : msg.includes('refusée') ? 'REFUSED' : 'INFO';
    return {
      id: n.id ?? n.eventId ?? msg + n.createdAt,
      message: msg,
      reference: n.reference ?? '',
      createdAt: n.createdAt,
      kind,
    };
  }

  private dayLabel(iso: string): string {
    const d = new Date(iso);
    const today = new Date();
    const yesterday = new Date();
    yesterday.setDate(today.getDate() - 1);
    const same = (a: Date, b: Date) =>
      a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();
    if (same(d, today)) return "Aujourd'hui";
    if (same(d, yesterday)) return 'Hier';
    return d.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
  }
}
