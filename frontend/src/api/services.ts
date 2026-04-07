import api from "./client";

// --- Auth ---
export const login = (data: { username: string; password: string }) =>
  api.post("/auth/login", data).then((r) => r.data);

export const register = (data: { username: string; password: string; role: string }) =>
  api.post("/auth/register", data).then((r) => r.data);

// --- Tournaments ---
export const getTournaments = () => api.get("/tournaments").then((r) => r.data);
export const getTournament = (id: number) => api.get(`/tournaments/${id}`).then((r) => r.data);
export const createTournament = (data: any) => api.post("/tournaments", data).then((r) => r.data);
export const updateTournamentStatus = (id: number, status: string) =>
  api.patch(`/tournaments/${id}/status?status=${status}`).then((r) => r.data);

// --- Players ---
export const getPlayers = () => api.get("/players").then((r) => r.data);
export const createPlayer = (data: any) => api.post("/players", data).then((r) => r.data);

// --- Registrations ---
export const getRegistrations = (tournamentId: number) =>
  api.get(`/registrations/tournament/${tournamentId}`).then((r) => r.data);
export const registerSingles = (data: any) => api.post("/registrations/singles", data).then((r) => r.data);
export const registerDoubles = (data: any) => api.post("/registrations/doubles", data).then((r) => r.data);
export const cancelSingles = (id: number) => api.delete(`/registrations/singles/${id}`);
export const cancelDoubles = (id: number) => api.delete(`/registrations/doubles/${id}`);

// --- Courts ---
export const getCourts = (tournamentId: number) =>
  api.get(`/courts/tournament/${tournamentId}`).then((r) => r.data);
export const createCourt = (data: any) => api.post("/courts", data).then((r) => r.data);
export const allocateCourt = (data: any) => api.post("/courts/allocate", data).then((r) => r.data);

// --- Groups ---
export const getGroups = (categoryId: number) =>
  api.get(`/groups/category/${categoryId}`).then((r) => r.data);
export const generateGroups = (categoryId: number, data: any) =>
  api.post(`/groups/generate/${categoryId}`, data).then((r) => r.data);
export const moveGroupEntry = (entryId: number, data: any) =>
  api.patch(`/groups/entry/${entryId}/move`, data).then((r) => r.data);
export const clearGroups = (categoryId: number) =>
  api.delete(`/groups/category/${categoryId}`);

// --- Matches ---
export const getMatchesByCategory = (categoryId: number) =>
  api.get(`/matches/category/${categoryId}`).then((r) => r.data);
export const getMatchesByTournament = (tournamentId: number) =>
  api.get(`/matches/tournament/${tournamentId}`).then((r) => r.data);
export const generateMatches = (categoryId: number) =>
  api.post(`/matches/generate/${categoryId}`).then((r) => r.data);
export const overrideMatchCourt = (matchId: number, data: any) =>
  api.patch(`/matches/${matchId}/court`, data).then((r) => r.data);
export const updateMatchStatus = (matchId: number, data: any) =>
  api.patch(`/matches/${matchId}/status`, data).then((r) => r.data);

// --- Scoring ---
export const getScoringConfig = (categoryId: number) =>
  api.get(`/scoring/config/${categoryId}`).then((r) => r.data);
export const saveScoringConfig = (categoryId: number, data: any) =>
  api.post(`/scoring/config/${categoryId}`, data).then((r) => r.data);
export const submitScores = (matchId: number, data: any) =>
  api.post(`/scoring/match/${matchId}/games`, data).then((r) => r.data);
export const getMatchScores = (matchId: number) =>
  api.get(`/scoring/match/${matchId}`).then((r) => r.data);

// --- Standings ---
export const getStandingsByCategory = (categoryId: number) =>
  api.get(`/standings/category/${categoryId}`).then((r) => r.data);
export const getStandingsByGroup = (groupId: number) =>
  api.get(`/standings/group/${groupId}`).then((r) => r.data);
export const markAdvancement = (data: any) =>
  api.post("/standings/advance", data).then((r) => r.data);

// --- Knockout ---
export const generateKnockout = (categoryId: number, data: any) =>
  api.post(`/knockout/generate/${categoryId}`, data).then((r) => r.data);
export const getKnockoutBracket = (categoryId: number) =>
  api.get(`/knockout/category/${categoryId}`).then((r) => r.data);
export const submitKnockoutScores = (matchId: number, data: any) =>
  api.post(`/knockout/match/${matchId}/scores`, data).then((r) => r.data);
export const getKnockoutPodium = (categoryId: number) =>
  api.get(`/knockout/category/${categoryId}/podium`).then((r) => r.data);
