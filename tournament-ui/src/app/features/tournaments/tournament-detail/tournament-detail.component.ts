import {
  Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TournamentService } from '../../../core/services/tournament.service';
import { AuthService } from '../../../core/services/auth.service';
import { MatchService } from '../../../core/services/match.service';
import { Tournament } from '../../../shared/models/tournament.model';
import { Team } from '../../../shared/models/team.model';
import { Match, MatchResultRequest } from '../../../shared/models/match.model';
import { Ranking } from '../../../shared/models/ranking.model';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { BracketComponent } from '../../../shared/components/bracket/bracket.component';

type Tab = 'overview' | 'teams' | 'matches' | 'rankings';

@Component({
  selector: 'app-tournament-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, LoadingSpinner, BracketComponent],
  templateUrl: './tournament-detail.component.html',
  styleUrls: ['./tournament-detail.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class TournamentDetail implements OnInit {

  tournament: Tournament | null = null;
  teams: Team[]       = [];
  matches: Match[]    = [];
  rankings: Ranking[] = [];

  activeTab: Tab = 'overview';
  loading        = true;
  error          = '';
  actionMsg      = '';
  actionError    = '';

  // Match result form
  resultForm: {
    [matchId: number]: {
      scoreTeam1: number;
      scoreTeam2: number;
      winnerTeamId?: number;
    }
  } = {};

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private tournamentService: TournamentService,
    private matchService: MatchService,
    public  authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadAll(id);
  }

  loadAll(id: number): void {
    this.loading = true;

    this.tournamentService.getById(id).subscribe({
      next: (t) => {
        this.tournament = t;
        this.loading    = false;
        this.cdr.markForCheck();
        this.loadTeams(id);
        this.loadMatches(id);
        this.loadRankings(id);
      },
      error: () => {
        this.error   = 'Tournament not found.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadTeams(id: number): void {
    this.tournamentService.getTeams(id).subscribe({
      next: (teams) => { this.teams = teams; this.cdr.markForCheck(); }
    });
  }

  loadMatches(id: number): void {
    this.tournamentService.getMatches(id).subscribe({
      next: (matches) => {
        this.matches = matches;
        // Pre-fill result form for each match
        matches.forEach(m => {
          this.resultForm[m.id] = {
            scoreTeam1: 0,
            scoreTeam2: 0
          };
        });
        this.cdr.markForCheck();
      }
    });
  }

  loadRankings(id: number): void {
    this.tournamentService.getRankings(id).subscribe({
      next: (r) => { this.rankings = r; this.cdr.markForCheck(); }
    });
  }

  // ── Tab navigation ─────────────────────────────────────

  setTab(tab: Tab): void { this.activeTab = tab; }

  // ── Admin actions ──────────────────────────────────────

  generateMatches(): void {
    if (!this.tournament) return;
    this.tournamentService.generateMatches(this.tournament.id).subscribe({
      next: () => {
        this.actionMsg = 'Matches generated successfully!';
        this.loadMatches(this.tournament!.id);
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = err.error?.message || 'Failed to generate matches.';
        this.cdr.markForCheck();
      }
    });
  }

  submitResult(matchId: number): void {
    const form = this.resultForm[matchId];
    if (!form) return;

    const request: MatchResultRequest = {
      scoreTeam1:  form.scoreTeam1,
      scoreTeam2:  form.scoreTeam2,
      winnerTeamId: form.winnerTeamId
    };

    this.matchService.submitResult(matchId, request).subscribe({
      next: () => {
        this.actionMsg = 'Result submitted!';
        this.loadMatches(this.tournament!.id);
        this.loadRankings(this.tournament!.id);
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = err.error?.message || 'Failed to submit result.';
        this.cdr.markForCheck();
      }
    });
  }

  // ── Helpers ────────────────────────────────────────────

  getMatchesByRound(): { round: number; matches: Match[] }[] {
    const rounds = new Map<number, Match[]>();
    this.matches.forEach(m => {
      if (!rounds.has(m.round)) rounds.set(m.round, []);
      rounds.get(m.round)!.push(m);
    });
    return Array.from(rounds.entries())
      .map(([round, matches]) => ({ round, matches }))
      .sort((a, b) => a.round - b.round);
  }

  getStatusClass(status: string): string {
    return {
      UPCOMING:  'badge-upcoming',
      ONGOING:   'badge-ongoing',
      COMPLETED: 'badge-completed',
      CANCELLED: 'badge-cancelled'
    }[status] ?? '';
  }

  getMatchStatusClass(status: string): string {
    return {
      SCHEDULED: 'match-scheduled',
      ONGOING:   'match-ongoing',
      COMPLETED: 'match-completed',
      CANCELLED: 'match-cancelled'
    }[status] ?? '';
  }

  isDraw(form: any): boolean {
    return form.scoreTeam1 === form.scoreTeam2
        && form.scoreTeam1 > 0;
  }

  clearMessages(): void {
    this.actionMsg   = '';
    this.actionError = '';
  }

  navigateToCreateTeam(): void {
    this.router.navigate(['/teams/create', this.tournament!.id]);
  }
}