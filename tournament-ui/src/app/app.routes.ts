import { Routes } from '@angular/router';
import { authGuard }   from './core/guards/auth.guard';
import { adminGuard }  from './core/guards/admin.guard';
import { playerGuard } from './core/guards/player.guard';
import { noAuthGuard } from './core/guards/no-auth.guard';

export const routes: Routes = [

  { path: '', redirectTo: '/auth/login', pathMatch: 'full' },

  // ── Auth (blocked for already-logged-in users) ──────────
  {
    path: 'auth',
    canActivate: [noAuthGuard],
    children: [
      {
        path: 'login',
        loadComponent: () =>
          import('./features/auth/login/login.component')
            .then(m => m.LoginComponent)
      },
      {
        path: 'register',
        loadComponent: () =>
          import('./features/auth/register/register.component')
            .then(m => m.RegisterComponent)
      }
    ]
  },

  // ── Public ─────────────────────────────────────────────
  {
    path: 'tournaments',
    loadComponent: () =>
      import('./features/tournaments/tournament-list/tournament-list.component')
        .then(m => m.TournamentList)
  },
  {
    path: 'tournaments/:id',
    loadComponent: () =>
      import('./features/tournaments/tournament-detail/tournament-detail.component')
        .then(m => m.TournamentDetail)
  },

  // ── Player ─────────────────────────────────────────────
  {
    path: 'player',
    canActivate: [authGuard, playerGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/player/dashboard/dashboard.component')
            .then(m => m.Dashboard)
      },
      {
        path: 'profile',
        loadComponent: () =>
          import('./features/player/profile/profile.component')
            .then(m => m.Profile)
      }
    ]
  },

  // ── Teams ──────────────────────────────────────────────
  {
    path: 'teams',
    canActivate: [authGuard, playerGuard],
    children: [
      {
        path: 'create/:tournamentId',
        loadComponent: () =>
          import('./features/teams/team-create/team-create.component')
            .then(m => m.TeamCreate)
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./features/teams/team-detail/team-detail.component')
            .then(m => m.TeamDetail)
      }
    ]
  },

  // ── Admin ──────────────────────────────────────────────
  {
    path: 'admin',
    canActivate: [authGuard, adminGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/admin/dashboard/dashboard.component')
            .then(m => m.Dashboard)
      },
      {
        path: 'games',
        loadComponent: () =>
          import('./features/admin/manage-games/manage-games.component')
            .then(m => m.ManageGames)
      },
      {
        path: 'tournaments',
        loadComponent: () =>
          import('./features/admin/manage-tournaments/manage-tournaments.component')
            .then(m => m.ManageTournaments)
      },
      {
        path: 'players',
        loadComponent: () =>
          import('./features/admin/manage-players/manage-players.component')
            .then(m => m.ManagePlayers)
      },
      {
        path: 'profile',
        loadComponent: () =>
          import('./features/admin/profile/profile.component')
            .then(m => m.AdminProfileComponent)
      }
    ]
  },

  {
    path: '**',
    loadComponent: () =>
      import('./shared/pages/not-found/not-found.component')
        .then(m => m.NotFoundComponent)
  }
];
