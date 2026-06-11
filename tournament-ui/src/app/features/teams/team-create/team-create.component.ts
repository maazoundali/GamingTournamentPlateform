import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder, FormGroup,
  ReactiveFormsModule, Validators
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TeamService } from '../../../core/services/team.service';
import { TournamentService } from '../../../core/services/tournament.service';
import { Tournament } from '../../../shared/models/tournament.model';
import { extractErrorMessage } from '../../../core/utils/error.utils';
import { LoadingSpinner } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-team-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, LoadingSpinner],
  templateUrl: './team-create.component.html',
  styleUrls: ['./team-create.component.scss']
})
export class TeamCreate implements OnInit {

  form: FormGroup;
  tournament: Tournament | null = null;
  tournamentId = 0;
  loading      = false;
  loadingTournament = true;
  error        = '';

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private teamService: TeamService,
    private tournamentService: TournamentService,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      name:    ['', [Validators.required, Validators.maxLength(100)]],
      tag:     ['', [Validators.maxLength(10)]],
      logoUrl: ['']
    });
  }

  ngOnInit(): void {
    this.tournamentId = Number(
      this.route.snapshot.paramMap.get('tournamentId')
    );
    this.tournamentService.getById(this.tournamentId).subscribe({
      next: (t) => {
        this.tournament        = t;
        this.loadingTournament = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.error             = extractErrorMessage(err, 'Tournament not found.');
        this.loadingTournament = false;
        this.cdr.detectChanges();
      }
    });
  }

  get name()    { return this.form.get('name')!; }
  get tag()     { return this.form.get('tag')!; }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    this.loading = true;
    this.error   = '';

    this.teamService.createTeam(this.tournamentId, this.form.value)
      .subscribe({
        next: (team) => {
          this.router.navigate(['/teams', team.id]);
        },
        error: (err) => {
          this.error = extractErrorMessage(err, 'Failed to create team.');  
          this.loading = false;
          this.cdr.detectChanges();
        }
      });
  }
}
