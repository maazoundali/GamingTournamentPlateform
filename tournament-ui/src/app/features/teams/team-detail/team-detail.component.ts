import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { TeamService } from '../../../core/services/team.service';
import { PlayerService } from '../../../core/services/player.service';
import { AuthService } from '../../../core/services/auth.service';
import { Team } from '../../../shared/models/team.model';
import { PlayerSuggestion } from '../../../shared/models/player.model';
import { DialogService } from '../../../shared/components/confirm-dialog/dialog.service';
import { extractErrorMessage } from '../../../core/utils/error.utils';

@Component({
  selector: 'app-team-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './team-detail.component.html',
  styleUrls: ['./team-detail.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class TeamDetail implements OnInit {

  private destroyRef = inject(DestroyRef);

  team: Team | null = null;
  loading           = true;
  error             = '';
  actionMsg         = '';
  actionError       = '';

  inviteForm: FormGroup;
  showInviteForm  = false;
  suggestions: PlayerSuggestion[] = [];
  private searchInput$ = new Subject<string>();

  constructor(
    private route: ActivatedRoute,
    private teamService: TeamService,
    private playerService: PlayerService,
    public  authService: AuthService,
    private fb: FormBuilder,
    private dialogService: DialogService,
    private cdr: ChangeDetectorRef
  ) {
    this.inviteForm = this.fb.group({
      username: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadTeam(id);

    this.searchInput$.pipe(
      debounceTime(250),
      distinctUntilChanged(),
      switchMap(q => q.length >= 2 ? this.playerService.search(q) : [[]]),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(results => {
      this.suggestions = results as PlayerSuggestion[];
      this.cdr.markForCheck();
    });
  }

  loadTeam(id: number): void {
    this.teamService.getTeamById(id).subscribe({
      next: (t) => {
        this.team    = t;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error   = extractErrorMessage(err, 'Team not found.');
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  // ── Autocomplete ───────────────────────────────────────

  onUsernameInput(event: Event): void {
    const q = (event.target as HTMLInputElement).value;
    this.searchInput$.next(q);
  }

  selectSuggestion(s: PlayerSuggestion): void {
    this.inviteForm.patchValue({ username: s.username });
    this.suggestions = [];
  }

  // ── Invite Player ──────────────────────────────────────

  invitePlayer(): void {
    if (this.inviteForm.invalid || !this.team) return;

    this.teamService.invitePlayer(
      this.team.id, this.inviteForm.value
    ).subscribe({
      next: (updated) => {
        this.team           = updated;
        this.actionMsg      = `Invitation sent!`;
        this.showInviteForm = false;
        this.suggestions    = [];
        this.inviteForm.reset();
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Failed to invite player.');
        this.cdr.markForCheck();
      }
    });
  }

  // ── Leave Team ─────────────────────────────────────────

leaveTeam(): void {
  this.dialogService.confirm({
    title: 'Leave this team?',
    message: 'You will be removed from the roster.',
    confirmLabel: 'Leave Team',
    type: 'warning'
  }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => {
    if (!confirmed) return;

    this.teamService.leaveTeam(this.team!.id).subscribe({
      next: () => {
        this.actionMsg = 'You left the team.';
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Failed to leave team.');
        this.cdr.markForCheck();
      }
    });
  });
}

// Add kickMember
kickMember(playerId: number, nickname: string): void {
  this.dialogService.confirm({
    title: `Kick ${nickname}?`,
    message: 'They will be removed from the roster and can be re-invited.',
    confirmLabel: 'Kick Player',
    type: 'danger'
  }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => {
    if (!confirmed) return;

    this.teamService.kickMember(this.team!.id, playerId).subscribe({
      next: (updated) => {
        this.team      = updated;
        this.actionMsg = `${nickname} was removed from the team.`;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Failed to kick.');
        this.cdr.markForCheck();
      }
    });
  });
}

// Add setSubstitute
setSubstitute(playerId: number, nickname: string): void {
  this.dialogService.confirm({
    title: `Make ${nickname} a substitute?`,
    message: 'They will remain on the team but as a substitute player.',
    confirmLabel: 'Set as Sub',
    type: 'warning'
  }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => {
    if (!confirmed) return;

    this.teamService.setSubstitute(this.team!.id, playerId).subscribe({
      next: (updated) => {
        this.team      = updated;
        this.actionMsg = `${nickname} is now a substitute.`;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Failed to set substitute.');
        this.cdr.markForCheck();
      }
    });
  });
}


// Add promoteMember
promoteMember(playerId: number, nickname: string): void {
  this.teamService.promoteMember(this.team!.id, playerId).subscribe({
    next: (updated) => {
      this.team      = updated;
      this.actionMsg = `${nickname} promoted to full member.`;
      this.cdr.markForCheck();
    },
    error: (err) => {
      this.actionError = extractErrorMessage(err, 'Failed to promote member.');
      this.cdr.markForCheck();
    }
  });
}

  // ── Helpers ────────────────────────────────────────────

  isTeamAtCapacity(): boolean {
    if (!this.team) return false;
    const active = this.team.members.filter(
      m => m.invitationStatus === 'ACCEPTED' || m.invitationStatus === 'PENDING'
    ).length;
    return active >= this.team.teamSize;
  }

  isCaptain(): boolean {
  const currentId = this.authService.getCurrentUserId();
  if (!currentId || !this.team) return false;
  // Force both to numbers to avoid type mismatch
  return Number(this.team.captainId) === Number(currentId);
  }

  clearMessages(): void {
    this.actionMsg   = '';
    this.actionError = '';
  }
}
