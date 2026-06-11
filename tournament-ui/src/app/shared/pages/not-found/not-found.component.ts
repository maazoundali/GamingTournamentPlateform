import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="nf-wrapper">

      <!-- Floating orbs -->
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>

      <div class="nf-card">

        <!-- Glitching 404 -->
        <div class="nf-code" aria-hidden="true">
          <span class="digit" data-text="4">4</span>
          <span class="digit zero" data-text="0">0</span>
          <span class="digit" data-text="4">4</span>
        </div>

        <div class="nf-icon">
          <span class="material-icons-round">wifi_off</span>
        </div>

        <h1 class="nf-title">Page Not Found</h1>
        <p class="nf-message">
          The page you're looking for doesn't exist or has been moved.
        </p>

        <div class="nf-actions">
          <a routerLink="/tournaments" class="btn btn-primary">
            <span class="material-icons-round" style="font-size:16px">emoji_events</span>
            Browse Tournaments
          </a>
          <a routerLink="/" class="btn btn-secondary">
            <span class="material-icons-round" style="font-size:16px">home</span>
            Go Home
          </a>
        </div>

      </div>
    </div>
  `,
  styles: [`
    .nf-wrapper {
      min-height: 85vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 2rem;
      position: relative;
      overflow: hidden;
    }

    .orb {
      position: absolute;
      border-radius: 50%;
      filter: blur(80px);
      pointer-events: none;
      animation: orbFloat 10s ease-in-out infinite;
    }
    .orb-1 { width: 350px; height: 350px; background: rgba(0,245,255,0.06); top: -10%; left: -5%; }
    .orb-2 { width: 280px; height: 280px; background: rgba(123,47,255,0.06); bottom: -5%; right: 0; animation-delay: -5s; }

    @keyframes orbFloat {
      0%,100% { transform: translate(0,0); }
      50%      { transform: translate(20px,-15px); }
    }

    .nf-card {
      text-align: center;
      position: relative;
      z-index: 1;
      max-width: 520px;
      width: 100%;
      padding: 3rem 2rem;
    }

    /* Glitch 404 */
    .nf-code {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 0.25rem;
      margin-bottom: 1.5rem;
      line-height: 1;
    }

    .digit {
      font-family: var(--font-display);
      font-size: clamp(6rem, 18vw, 10rem);
      font-weight: 900;
      color: transparent;
      -webkit-text-stroke: 2px var(--cyan);
      position: relative;
      animation: glitchShift 4s ease-in-out infinite;

      &::before, &::after {
        content: attr(data-text);
        position: absolute;
        top: 0; left: 0;
        width: 100%; height: 100%;
        font-family: var(--font-display);
        font-size: inherit;
        font-weight: 900;
        -webkit-text-stroke: 0;
      }

      &::before {
        color: var(--cyan);
        clip-path: polygon(0 0, 100% 0, 100% 35%, 0 35%);
        animation: glitchTop 4s ease-in-out infinite;
      }

      &::after {
        color: var(--purple);
        clip-path: polygon(0 65%, 100% 65%, 100% 100%, 0 100%);
        animation: glitchBot 4s ease-in-out infinite;
      }
    }

    .digit.zero {
      -webkit-text-stroke-color: var(--purple);
      animation-delay: -2s;
    }

    @keyframes glitchShift {
      0%, 90%, 100% { transform: translate(0); }
      92%            { transform: translate(-3px, 1px); }
      94%            { transform: translate(3px, -1px); }
      96%            { transform: translate(-2px, 2px); }
    }

    @keyframes glitchTop {
      0%, 90%, 100% { transform: translate(0); opacity: 1; }
      92%            { transform: translate(-4px, 0); opacity: 0.8; }
      94%            { transform: translate(4px, 0); opacity: 0.8; }
    }

    @keyframes glitchBot {
      0%, 90%, 100% { transform: translate(0); opacity: 1; }
      93%            { transform: translate(4px, 0); opacity: 0.7; }
      95%            { transform: translate(-4px, 0); opacity: 0.7; }
    }

    .nf-icon {
      margin-bottom: 1.25rem;
      .material-icons-round {
        font-size: 2.5rem !important;
        color: var(--text-secondary);
        opacity: 0.5;
        animation: iconPulse 3s ease-in-out infinite;
      }
    }

    @keyframes iconPulse {
      0%,100% { opacity: 0.4; }
      50%      { opacity: 0.8; }
    }

    .nf-title {
      font-family: var(--font-display);
      font-size: 1.5rem;
      font-weight: 800;
      color: var(--text-primary);
      margin-bottom: 0.75rem;
      letter-spacing: 0.05em;
    }

    .nf-message {
      color: var(--text-secondary);
      font-size: 0.95rem;
      line-height: 1.6;
      margin-bottom: 2rem;
    }

    .nf-actions {
      display: flex;
      gap: 1rem;
      justify-content: center;
      flex-wrap: wrap;

      .btn {
        display: inline-flex;
        align-items: center;
        gap: 0.4rem;
      }
    }
  `]
})
export class NotFoundComponent {}
