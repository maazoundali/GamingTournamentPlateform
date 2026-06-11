import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { RouterLink, ActivatedRoute } from '@angular/router';
import { PlayerService } from '../../../core/services/player.service';
import { TeamService } from '../../../core/services/team.service';
import { MatchService } from '../../../core/services/match.service';
import { AuthService } from '../../../core/services/auth.service';
import { Player } from '../../../shared/models/player.model';
import { Team } from '../../../shared/models/team.model';
import { Match } from '../../../shared/models/match.model';
import { Tournament } from '../../../shared/models/tournament.model';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

type Tab = 'overview' | 'teams' | 'matches' | 'invitations' | 'tournaments';

@Component({
  selector: 'app-player-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, LoadingSpinner],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Dashboard implements OnInit {

  private destroyRef = inject(DestroyRef);

  player: Player | null       = null;
  myTeams: Team[]             = [];
  myMatches: Match[]          = [];
  myTournaments: Tournament[] = [];
  invitations: Team[]         = [];

  activeTab: Tab = 'overview';
  loading        = true;
  error          = '';
  actionMsg      = '';
  actionError    = '';

  constructor(
    private playerService: PlayerService,
    private teamService: TeamService,
    private matchService: MatchService,
    public  authService: AuthService,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadProfile();
    const tab = this.route.snapshot.queryParamMap.get('tab') as Tab | null;
    if (tab) this.activeTab = tab;

    // Refresh invitations and teams when the notification bell accepts/declines
    this.teamService.invitationsChanged$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.loadInvitations();
        this.loadMyTeams();
      });
  }

  loadProfile(): void {
    this.loading = true;
    this.playerService.getMyProfile().subscribe({
      next: (p) => {
        this.player  = p;
        this.loading = false;
        this.cdr.markForCheck();
        this.loadMatches(p.id);
        this.loadTournaments();
        this.loadInvitations();
        this.loadMyTeams();
      },
      error: (err) => {
        this.error   = extractErrorMessage(err, 'Failed to load profile.');
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadMatches(playerId: number): void {
  this.matchService.getPlayerMatches(playerId).subscribe({
    next: (m) => { this.myMatches = m; this.cdr.markForCheck(); },
    error: (err) => {
      this.actionError = extractErrorMessage(err, 'Failed to load matches.');
      this.cdr.markForCheck();
    }
  });
}

  loadTournaments(): void {
  this.playerService.getMyTournaments().subscribe({
    next: (t) => { this.myTournaments = t; this.cdr.markForCheck(); },
    error: (err) => {
      this.actionError = extractErrorMessage(err, 'Failed to load tournaments.');
      this.cdr.markForCheck();
    }
  });
}

  loadInvitations(): void {
  this.teamService.getMyInvitations().subscribe({
    next: (inv) => { this.invitations = inv; this.cdr.markForCheck(); },
    error: (err) => {
      this.actionError = extractErrorMessage(err, 'Failed to load invitations.');
      this.cdr.markForCheck();
    }
  });
}

  loadMyTeams(): void {
  this.teamService.getMyTeams().subscribe({
    next: (teams) => { this.myTeams = teams; this.cdr.markForCheck(); },
    error: (err) => {
      this.actionError = extractErrorMessage(err, 'Failed to load teams.');
      this.cdr.markForCheck();
    }
  });
}

  acceptInvitation(teamId: number): void {
    this.teamService.acceptInvitation(teamId).subscribe({
      next: () => {
        this.actionMsg = 'Invitation accepted!';
        this.loadInvitations();
        this.loadMyTeams();
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Failed to accept.');
        this.cdr.markForCheck();
      }
    });
  }

  declineInvitation(teamId: number): void {
    this.teamService.declineInvitation(teamId).subscribe({
      next: () => {
        this.actionMsg = 'Invitation declined.';
        this.loadInvitations();
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Failed to decline.');
        this.cdr.markForCheck();
      }
    });
  }

  setTab(tab: Tab): void { this.activeTab = tab; }

  getUpcomingMatches(): Match[] {
    return this.myMatches.filter(m => m.status === 'SCHEDULED');
  }

  getCompletedMatches(): Match[] {
    return this.myMatches.filter(m => m.status === 'COMPLETED');
  }

  getStatusClass(status: string): string {
    return {
      UPCOMING:  'badge-upcoming',
      ONGOING:   'badge-ongoing',
      COMPLETED: 'badge-completed',
      CANCELLED: 'badge-cancelled'
    }[status] ?? '';
  }

  get activeTeams(): Team[] {
    return this.myTeams.filter(t => t.status === 'FORMING' || t.status === 'READY');
  }

  get pastTeams(): Team[] {
    return this.myTeams.filter(t => t.status === 'ELIMINATED' || t.status === 'WINNER');
  }

  getTeamStatusColor(status: string): string {
    return {
      FORMING:    'team-forming',
      READY:      'team-ready',
      ELIMINATED: 'team-eliminated',
      WINNER:     'team-winner'
    }[status] ?? '';
  }

  clearMessages(): void {
    this.actionMsg   = '';
    this.actionError = '';
  }
}