import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

const CREDIT = 'http://localhost:9999/CREDIT-SERVICE';
const NOTIF = 'http://localhost:9999/NOTIFICATION-SERVICE';

@Injectable({ providedIn: 'root' })
export class CreditApi {
  private http = inject(HttpClient);
  create(amount: number, durationMonths: number) { return this.http.post<any>(`${CREDIT}/credit-requests`, { amount, durationMonths }); }
  mine() { return this.http.get<any[]>(`${CREDIT}/credit-requests/mine`); }
  all() { return this.http.get<any[]>(`${CREDIT}/credit-requests`); }
  decide(ref: string, accepted: boolean, reason: string) {
    return this.http.put<any>(`${CREDIT}/credit-requests/${ref}/decision`, { accepted, reason });
  }
  stats(from?: string, to?: string) {
    let p = new HttpParams();
    if (from) p = p.set('from', new Date(from).toISOString());
    if (to) p = p.set('to', new Date(to + 'T23:59:59').toISOString());
    return this.http.get<any>(`${CREDIT}/credit-requests/stats`, { params: p });
  }
  notifications() { return this.http.get<any[]>(`${NOTIF}/notifications/mine`); }
  linkCode() { return this.http.post<any>(`${CREDIT}/telegram/link-code`, {}); }
}
