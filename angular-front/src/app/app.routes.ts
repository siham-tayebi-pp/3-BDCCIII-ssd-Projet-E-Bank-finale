import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { MyRequests } from './my-requests/my-requests';
import { Notifications } from './notifications/notifications';
import { TelegramLink } from './telegram-link/telegram-link';
import { AdvisorRequests } from './advisor-requests/advisor-requests';
import { Dashboard } from './dashboard/dashboard';
import {roleGuard} from './guards/role-guard-guard';
import {CreditForm} from './credit-form/credit-form';

export const routes: Routes = [
  { path: 'accounts', component: Accounts },
  { path: 'bot', component: BotUi },
  { path: 'credit/new', component: CreditForm, canActivate: [roleGuard('CLIENT')] },
  { path: 'credit/mine', component: MyRequests, canActivate: [roleGuard('CLIENT')] },
  { path: 'notifications', component: Notifications, canActivate: [roleGuard('CLIENT')] },
  { path: 'telegram', component: TelegramLink, canActivate: [roleGuard('CLIENT')] },
  { path: 'advisor/requests', component: AdvisorRequests, canActivate: [roleGuard('ADVISOR')] },
  { path: 'advisor/dashboard', component: Dashboard, canActivate: [roleGuard('ADVISOR')] },
];
