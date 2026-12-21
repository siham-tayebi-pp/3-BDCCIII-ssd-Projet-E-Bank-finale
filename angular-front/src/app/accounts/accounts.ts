import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Account, AccountListState, RequestStatus } from '../model/account.model';
import { catchError, map, Observable, of, startWith } from 'rxjs';

@Component({
  selector: 'app-accounts',
  imports: [AsyncPipe, DatePipe, DecimalPipe, FormsModule],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class Accounts {
  private http = inject(HttpClient);

  protected readonly RequestStatus = RequestStatus;
  query = signal('');

  accounts$: Observable<AccountListState | null> = this.load();

  /** Liste filtrée (id, type ou client) et totaux calculés à partir de la liste. */
  filter(accounts: Account[] | undefined): Account[] {
    const q = this.query().trim().toLowerCase();
    const list = accounts ?? [];
    if (!q) return list;
    return list.filter(a =>
      [a.id, a.type, a.customerId].some(v => String(v ?? '').toLowerCase().includes(q)));
  }

  totalBalance(accounts: Account[] | undefined): number {
    return (accounts ?? []).reduce((sum, a) => sum + (a.balance ?? 0), 0);
  }

  count(accounts: Account[] | undefined): number {
    return accounts?.length ?? 0;
  }

  reload() {
    this.accounts$ = this.load();
  }

  private load(): Observable<AccountListState | null> {
    return this.http.get<Account[]>('http://localhost:9999/EBANK-SERVICE/accounts').pipe(
      map(resp => ({ accounts: resp, status: RequestStatus.SUCCESS }) as AccountListState),
      catchError(err => of({
        status: RequestStatus.ERROR,
        errorMessage: err.status === 401 ? 'Session expirée, reconnectez-vous.'
          : err.status === 403 ? 'Accès refusé.'
            : err.statusText || 'Impossible de charger les comptes.',
      } as AccountListState)),
      startWith(null),   // état « chargement » tant que la réponse n'est pas arrivée
    );
  }
}
