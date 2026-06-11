export interface AppNotification {
  id: number;
  message: string;
  teamId?: number;
  read: boolean;
  createdAt: string;
}
