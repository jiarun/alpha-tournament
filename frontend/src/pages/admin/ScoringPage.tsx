import { useState, useEffect } from "react";
import { getTournaments, getMatchesByCategory, submitScores, getMatchScores, saveScoringConfig, getScoringConfig } from "../../api/services";
import type { Tournament, Match, MatchScore } from "../../types";
import { Card, CardHeader, CardBody, Input, Select, Badge, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { ChevronDown, ChevronUp, Settings } from "lucide-react";

export default function ScoringPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(null);
  const [matches, setMatches] = useState<Match[]>([]);
  const [loading, setLoading] = useState(false);
  const [expandedMatch, setExpandedMatch] = useState<number | null>(null);
  const [matchScores, setMatchScores] = useState<Record<number, MatchScore>>({});
  const [scoreInputs, setScoreInputs] = useState<Record<number, { s1: number; s2: number }[]>>({});
  const [saving, setSaving] = useState<number | null>(null);
  const [showConfig, setShowConfig] = useState(false);
  const [config, setConfig] = useState({ bestOf: 3, pointsToWin: 21, winByPoints: 2, maxPoints: 30 });

  useEffect(() => {
    getTournaments().then((t) => { setTournaments(t); if (t.length > 0) selectTournament(t[0]); });
  }, []);

  const selectTournament = (t: Tournament) => {
    setSelectedTournament(t);
    if (t.categories.length > 0) setSelectedCategoryId(t.categories[0].id);
  };

  useEffect(() => { if (selectedCategoryId) { fetchMatches(); loadConfig(); } }, [selectedCategoryId]);

  const fetchMatches = async () => {
    if (!selectedCategoryId) return;
    setLoading(true);
    try { setMatches(await getMatchesByCategory(selectedCategoryId)); }
    finally { setLoading(false); }
  };

  const loadConfig = async () => {
    if (!selectedCategoryId) return;
    try { const c = await getScoringConfig(selectedCategoryId); setConfig(c); }
    catch {}
  };

  const toggleMatch = async (matchId: number) => {
    if (expandedMatch === matchId) { setExpandedMatch(null); return; }
    setExpandedMatch(matchId);
    if (!matchScores[matchId]) {
      try {
        const score = await getMatchScores(matchId);
        setMatchScores((prev) => ({ ...prev, [matchId]: score }));
        const inputs = score.games.length > 0
          ? score.games.map((g: any) => ({ s1: g.scoreParticipantOne, s2: g.scoreParticipantTwo }))
          : [{ s1: 0, s2: 0 }];
        setScoreInputs((prev) => ({ ...prev, [matchId]: inputs }));
      } catch {
        setScoreInputs((prev) => ({ ...prev, [matchId]: [{ s1: 0, s2: 0 }] }));
      }
    }
  };

  const addGame = (matchId: number) =>
    setScoreInputs((prev) => ({ ...prev, [matchId]: [...(prev[matchId] ?? []), { s1: 0, s2: 0 }] }));

  const updateScore = (matchId: number, idx: number, key: "s1" | "s2", val: number) =>
    setScoreInputs((prev) => ({
      ...prev,
      [matchId]: prev[matchId].map((g, i) => i === idx ? { ...g, [key]: val } : g),
    }));

  const handleSubmit = async (match: Match) => {
    setSaving(match.id);
    try {
      const games = (scoreInputs[match.id] ?? []).map((g, i) => ({
        gameNumber: i + 1, scoreParticipantOne: g.s1, scoreParticipantTwo: g.s2,
      }));
      const result = await submitScores(match.id, { games });
      setMatchScores((prev) => ({ ...prev, [match.id]: result }));
      fetchMatches();
    } finally { setSaving(null); }
  };

  const handleSaveConfig = async () => {
    if (!selectedCategoryId) return;
    await saveScoringConfig(selectedCategoryId, config);
    setShowConfig(false);
  };

  const getParticipantName = (m: Match, side: "one" | "two") =>
    m.type === "SINGLES" ? (side === "one" ? m.playerOne?.name : m.playerTwo?.name)
      : (side === "one" ? m.teamOne?.name : m.teamTwo?.name);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Scoring</h1>
        <Button variant="secondary" onClick={() => setShowConfig(!showConfig)}>
          <Settings className="w-4 h-4" /> Config
        </Button>
      </div>

      {showConfig && (
        <Card>
          <CardHeader><h2 className="font-semibold">Scoring Configuration</h2></CardHeader>
          <CardBody>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4">
              <Input label="Best Of" type="number" min={1} value={config.bestOf}
                onChange={(e) => setConfig({ ...config, bestOf: +e.target.value })} />
              <Input label="Points to Win" type="number" min={1} value={config.pointsToWin}
                onChange={(e) => setConfig({ ...config, pointsToWin: +e.target.value })} />
              <Input label="Win By" type="number" min={1} value={config.winByPoints}
                onChange={(e) => setConfig({ ...config, winByPoints: +e.target.value })} />
              <Input label="Max Points" type="number" min={1} value={config.maxPoints}
                onChange={(e) => setConfig({ ...config, maxPoints: +e.target.value })} />
            </div>
            <Button onClick={handleSaveConfig}>Save Config</Button>
          </CardBody>
        </Card>
      )}

      <div className="flex gap-2 flex-wrap">
        {tournaments.map((t) => (
          <button key={t.id} onClick={() => selectTournament(t)}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors
              ${selectedTournament?.id === t.id ? "bg-primary-600 text-white" : "bg-white border border-gray-200 text-gray-700 hover:bg-gray-50"}`}>
            {t.name}
          </button>
        ))}
      </div>

      {selectedTournament && (
        <Select label="Category" value={selectedCategoryId ?? ""}
          onChange={(e) => setSelectedCategoryId(+e.target.value)}
          options={selectedTournament.categories.map((c) => ({ value: c.id, label: c.category.replace(/_/g, " ") }))} />
      )}

      {loading ? <Spinner /> : matches.length === 0 ? <EmptyState message="No matches found." /> : (
        <div className="space-y-2">
          {matches.map((m) => {
            const score = matchScores[m.id];
            const inputs = scoreInputs[m.id] ?? [];
            const isExpanded = expandedMatch === m.id;
            return (
              <Card key={m.id}>
                <button className="w-full px-6 py-4 flex items-center justify-between text-left"
                  onClick={() => toggleMatch(m.id)}>
                  <div className="flex items-center gap-4">
                    <span className="text-xs text-gray-400 w-6">#{m.matchNumber}</span>
                    <div>
                      <p className="font-medium text-gray-900">
                        {getParticipantName(m, "one")} <span className="text-gray-400 mx-1">vs</span> {getParticipantName(m, "two")}
                      </p>
                      <p className="text-xs text-gray-400">{m.groupName} · {m.courtName ?? "No court"}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    {score && score.matchStatus === "COMPLETED" && (
                      <span className="text-sm font-semibold text-primary-600">
                        {score.gamesWonByOne} - {score.gamesWonByTwo}
                      </span>
                    )}
                    <Badge status={m.status} />
                    {isExpanded ? <ChevronUp className="w-4 h-4 text-gray-400" /> : <ChevronDown className="w-4 h-4 text-gray-400" />}
                  </div>
                </button>

                {isExpanded && (
                  <CardBody className="border-t border-gray-100">
                    {m.status === "COMPLETED" && score ? (
                      <div className="space-y-2">
                        {score.games.map((g) => (
                          <div key={g.id} className="flex items-center gap-4 text-sm">
                            <span className="text-gray-400 w-16">Game {g.gameNumber}</span>
                            <span className={`font-semibold ${g.gameWinner === "PARTICIPANT_ONE" ? "text-primary-600" : "text-gray-500"}`}>
                              {g.scoreParticipantOne}
                            </span>
                            <span className="text-gray-300">—</span>
                            <span className={`font-semibold ${g.gameWinner === "PARTICIPANT_TWO" ? "text-primary-600" : "text-gray-500"}`}>
                              {g.scoreParticipantTwo}
                            </span>
                          </div>
                        ))}
                        <p className="text-sm text-primary-600 font-medium mt-2">
                          Winner: {score.winner === "PARTICIPANT_ONE" ? getParticipantName(m, "one") : getParticipantName(m, "two")}
                        </p>
                      </div>
                    ) : (
                      <div className="space-y-3">
                        <div className="grid grid-cols-3 gap-2 text-xs font-medium text-gray-500 mb-1">
                          <span>Game</span>
                          <span>{getParticipantName(m, "one")}</span>
                          <span>{getParticipantName(m, "two")}</span>
                        </div>
                        {inputs.map((g, i) => (
                          <div key={i} className="grid grid-cols-3 gap-2 items-center">
                            <span className="text-sm text-gray-500">Game {i + 1}</span>
                            <Input type="number" min={0} value={g.s1}
                              onChange={(e) => updateScore(m.id, i, "s1", +e.target.value)} />
                            <Input type="number" min={0} value={g.s2}
                              onChange={(e) => updateScore(m.id, i, "s2", +e.target.value)} />
                          </div>
                        ))}
                        {inputs.length < config.bestOf && (
                          <Button variant="ghost" size="sm" onClick={() => addGame(m.id)}>+ Add Game</Button>
                        )}
                        <Button onClick={() => handleSubmit(m)} loading={saving === m.id}>Submit Scores</Button>
                      </div>
                    )}
                  </CardBody>
                )}
              </Card>
            );
          })}
        </div>
      )}
    </div>
  );
}
