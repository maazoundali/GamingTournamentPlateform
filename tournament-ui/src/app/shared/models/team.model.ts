export type TeamStatus = 'FORMING' | 'READY' | 'ELIMINATED' | 'WINNER';
export type TeamRole   = 'CAPTAIN' | 'MEMBER' | 'SUBSTITUTE';
export type InvitationStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED';

export interface TeamMember {
  playerId: number;
  username: string;
  nickname: string;
  country?: string;
  role: TeamRole;
  invitationStatus: InvitationStatus;
}

export interface Team {
  id: number;
  name: string;
  tag?: string;
  logoUrl?: string;
  tournamentId: number;
  tournamentName: string;
  captainId: number;
  captainNickname: string;
  status: TeamStatus;
  teamSize: number;
  acceptedMemberCount: number;
  members: TeamMember[];
  createdAt: string;
}

export interface TeamRequest {
  name: string;
  tag?: string;
  logoUrl?: string;
}

export interface InviteRequest {
  username: string;
}