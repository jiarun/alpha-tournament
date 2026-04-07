export interface Tournament {
  id: number;
  name: string;
  venue: string;
  startDate: string;
  endDate: string;
  status: string;
  categories: TournamentCategory[];
}

export interface TournamentCategory {
  id: number;
  category: string;
  maxPlayers: number;
}

export interface Player {
  id: number;
  fullName: string;
  dateOfBirth: string;
  gender: string;
  email: string;
  contactNumber: string;
  clubName?: string;
}

export interface Registration {
  id: number;
  type: "SINGLES" | "DOUBLES";
  status: "CONFIRMED" | "WAITLISTED";
  category: string;
  tournamentId: number;
  tournamentName: string;
  player?: PlayerInfo;
  playerOne?: PlayerInfo;
  playerTwo?: PlayerInfo;
  teamName?: string;
}

export interface PlayerInfo {
  id: number;
  fullName: string;
  email: string;
  gender: string;
  clubName?: string;
}

export interface Group {
  id: number;
  name: string;
  format: string;
  tournamentCategoryId: number;
  categoryName: string;
  entries: GroupEntry[];
}

export interface GroupEntry {
  id: number;
  seedNumber: number;
  type: "SINGLES" | "DOUBLES";
  playerId?: number;
  playerName?: string;
  clubName?: string;
  teamId?: number;
  teamName?: string;
  playerOneName?: string;
  playerTwoName?: string;
}

export interface Match {
  id: number;
  matchNumber: number;
  groupName: string;
  groupId: number;
  categoryName: string;
  tournamentId: number;
  status: string;
  scheduledTime: string;
  courtName?: string;
  courtId?: number;
  type: "SINGLES" | "DOUBLES";
  playerOne?: ParticipantInfo;
  playerTwo?: ParticipantInfo;
  teamOne?: ParticipantInfo;
  teamTwo?: ParticipantInfo;
}

export interface ParticipantInfo {
  id: number;
  name: string;
  clubName?: string;
  partnerName?: string;
}

export interface MatchScore {
  matchId: number;
  matchStatus: string;
  winner?: string;
  gamesWonByOne: number;
  gamesWonByTwo: number;
  games: GameScore[];
}

export interface GameScore {
  id: number;
  gameNumber: number;
  scoreParticipantOne: number;
  scoreParticipantTwo: number;
  gameWinner: string;
}

export interface GroupStandingResponse {
  groupId: number;
  groupName: string;
  standings: Standing[];
}

export interface Standing {
  id: number;
  rank: number;
  type: "SINGLES" | "DOUBLES";
  playerId?: number;
  playerName?: string;
  clubName?: string;
  teamId?: number;
  teamName?: string;
  playerOneName?: string;
  playerTwoName?: string;
  matchesPlayed: number;
  wins: number;
  losses: number;
  gamesWon: number;
  gamesLost: number;
  pointsScored: number;
  pointsConceded: number;
  gameRatio: number;
  pointRatio: number;
  advanced: boolean;
}

export interface KnockoutBracket {
  bracketId: number;
  tournamentCategoryId: number;
  categoryName: string;
  totalRounds: number;
  thirdPlaceMatch: boolean;
  rounds: KnockoutRound[];
}

export interface KnockoutRound {
  round: number;
  roundName: string;
  matches: KnockoutMatch[];
}

export interface KnockoutMatch {
  id: number;
  round: number;
  position: number;
  thirdPlace: boolean;
  status: string;
  type: string;
  scheduledTime?: string;
  courtName?: string;
  participantOne?: ParticipantInfo;
  participantTwo?: ParticipantInfo;
  participantOneBye: boolean;
  participantTwoBye: boolean;
  winner?: ParticipantInfo;
}

export interface Podium {
  tournamentCategoryId: number;
  categoryName: string;
  first: ParticipantInfo;
  second: ParticipantInfo;
  third?: ParticipantInfo;
}

export interface Court {
  id: number;
  name: string;
  tournamentId: number;
}

export interface AuthResponse {
  token: string;
  username: string;
  role: string;
}
