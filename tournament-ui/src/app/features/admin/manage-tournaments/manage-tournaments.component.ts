import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TournamentService } from '../../../core/services/tournament.service';
import { GameService } from '../../../core/services/game.service';
import { AuthService } from '../../../core/services/auth.service';
import { Tournament, TournamentStatus } from '../../../shared/models/tournament.model';
import { Game } from '../../../shared/models/game.model';
import { DialogService } from '../../../shared/components/confirm-dialog/dialog.service';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-manage-tournaments',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, LoadingSpinner],
  templateUrl: './manage-tournaments.component.html',
  styleUrls: ['./manage-tournaments.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ManageTournaments implements OnInit {

  private destroyRef = inject(DestroyRef);

  tournaments: Tournament[] = [];
  games: Game[]             = [];
  loading                   = true;
  error                     = '';
  actionMsg                 = '';
  actionError               = '';

  showForm                  = false;
  editingTournament: Tournament | null = null;
  form: FormGroup;

  formats = ['SOLO', 'DUO', 'TRIO', 'SQUAD'];
  teamSizes = [1, 2, 3, 5];

  constructor(
    private tournamentService: TournamentService,
    private gameService: GameService,
    private authService: AuthService,
    private fb: FormBuilder,
    private dialogService: DialogService,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      name:        ['', [Validators.required, Validators.maxLength(100)]],
      description: [''],
      organizer:   [''],
      gameId:      [null, Validators.required],
      format:      ['SOLO', Validators.required],
      teamSize:    [{ value: 1, disabled: true }],
      maxTeams:    [8, [Validators.required, Validators.min(2), Validators.max(64)]],
      startDate:   ['', Validators.required],
      endDate:     ['']
    });
  }

  ngOnInit(): void {
    this.load();
    this.loadGames();
  }

  load(): void {
    this.loading = true;
    this.tournamentService.getAll().subscribe({
      next: (t) => {
        this.tournaments = t;
        this.loading     = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        this.error   = extractErrorMessage(err, 'Failed to load tournaments.');
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadGames(): void {
  this.gameService.getAll().subscribe({
    next: (g) => {
      this.games = g;
      this.cdr.markForCheck();
    },
    error: (err) => {
      this.actionError = extractErrorMessage(err, 'Failed to load games.');
      this.cdr.markForCheck();
    }
  });
}

  // ── Format auto-sets teamSize ──────────────────────────

  onFormatChange(): void {
    const format = this.form.get('format')?.value;
    const sizeMap: Record<string, number> = {
      SOLO: 1, DUO: 2, TRIO: 3, SQUAD: 5
    };
    this.form.patchValue({ teamSize: sizeMap[format] ?? 1 });
  }

  // ── Open Forms ─────────────────────────────────────────

  openCreate(): void {
    this.editingTournament = null;
    this.form.reset({
      format: 'SOLO', teamSize: 1, maxTeams: 8
    });
    this.showForm = true;
  }

  openEdit(t: Tournament): void {
    this.editingTournament = t;
    this.form.patchValue({
      name:        t.name,
      description: t.description,
      organizer:   t.organizer, 
      gameId:      null,
      format:      t.format,
      teamSize:    t.teamSize,
      maxTeams:    t.maxTeams,
      startDate:   t.startDate,
      endDate:     t.endDate
    });
    this.showForm = true;
  }

  // ── Submit ─────────────────────────────────────────────

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    const adminId = this.authService.getCurrentUserId()!;
    const request = this.form.getRawValue();

    if (this.editingTournament) {
      this.tournamentService
        .update(this.editingTournament.id, request)
        .subscribe({
          next: () => {
            this.actionMsg = 'Tournament updated!';
            this.closeForm();
            this.load();
          },
          error: (err) => {
            this.actionError = extractErrorMessage(err, 'Update failed.');
            this.cdr.markForCheck();
          }
        });
    } else {
      this.tournamentService.create(request).subscribe({
        next: () => {
          this.actionMsg = 'Tournament created!';
          this.closeForm();
          this.load();
        },
        error: (err) => {
          this.actionError = extractErrorMessage(err, 'Create failed.');
          this.cdr.markForCheck();
        }
      });
    }
  }

  // ── Delete ─────────────────────────────────────────────

deleteTournament(t: Tournament): void {
  this.dialogService.confirm({
    title: `Delete "${t.name}"?`,
    message: 'All teams, matches and participations will be permanently deleted.',
    confirmLabel: 'Delete Tournament',
    type: 'danger'
  }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => {
    if (!confirmed) return;

    this.tournamentService.delete(t.id).subscribe({
      next: () => {
        this.actionMsg = `"${t.name}" deleted.`;
        this.load();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Delete failed.');
        this.cdr.markForCheck();
      }
    });
  });
}

  // ── Status Change ──────────────────────────────────────

  changeStatus(t: Tournament, status: TournamentStatus): void {
    this.tournamentService.updateStatus(t.id, status).subscribe({
      next: () => {
        this.actionMsg = `Status updated to ${status}.`;
        this.load();
      },
      error: (err) => {
        this.actionError = extractErrorMessage(err, 'Status update failed.');
        this.cdr.markForCheck();
      }
    });
  }

  closeForm(): void {
    this.showForm          = false;
    this.editingTournament = null;
    this.form.reset({ format: 'SOLO', teamSize: 1, maxTeams: 8 });
    this.cdr.markForCheck();
  }

  clearMessages(): void {
    this.actionMsg   = '';
    this.actionError = '';
  }

  getStatusClass(status: string): string {
    return {
      UPCOMING:  'badge-upcoming',
      ONGOING:   'badge-ongoing',
      COMPLETED: 'badge-completed',
      CANCELLED: 'badge-cancelled'
    }[status] ?? '';
  }

  get name()      { return this.form.get('name')!; }
  get gameId()    { return this.form.get('gameId')!; }
  get startDate() { return this.form.get('startDate')!; }
}
