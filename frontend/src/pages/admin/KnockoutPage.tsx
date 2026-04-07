import { useState, useEffect } from "react";
import { getTournaments, generateKnockout, getKnockoutBracket, submitKnockoutScores, getKnockoutPodium } from "../../api/services";
import type { Tournament, KnockoutBracket, KnockoutMatch, Podium } from "../../types";
import { Card, CardHeader, CardBody, Select, Badge, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { Trophy, RefreshCw } from "lucide-react";

export default function KnockoutPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(null);
  const [bracket, setBracket] = useState<KnockoutBracket | null>(null);
  const [podium, setPodium] = useState<Podium | null>(null);
  const [loading, setLoading] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [thirdPlace, setThirdPlace] = useState(false);
  const [scoringMatch, setScoringMatch] = useState<KnockoutMatch | null>(null);
  const [scoreInputs, setScoreInputs] = useState<{ s1: number; s2: number }[]>([{ s1: 0, s2: 0 }]);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    getTournaments().then((t) => { setTournaments(t); if (t.length > 0) selectTournament(t[0]); });
  }, []);

  const selectTournament = (t: Tournament) => {
    setSelectedTournament(t);
    if (t.categories.length > 0) setSelectedCategoryId(t.categories[0].id);
  };

  useEffect(() => { if (selectedCategoryId) fetchBracket(); }, [selectedCategoryId]);

  const fetchBracket = async () => {
    if (!selectedCategoryId) return;
    setLoading(true);
    try {
      const b = await getKnockoutBracket(selectedCategoryId);
      setBracket(b);
      try { setPodium(await getKnockoutPodium(selectedCategoryId)); } catch {}
    } catch { setBracket(null); }
    finally { setLoading(false); }
  };

  const handleGenerate = async () => {
    if (!selectedCategoryId) return;
    setGenerating(true);
    try { setBracket(await generateKnockout(selectedCategoryId, { thirdPlaceMatch: thirdPlace })); }
    finally { setGenerating(false); }
  };

  const handleSubmitScores = async () => {
    if (!scoringMatch) return;
    setSaving(true);
    try {
      await submitKnockoutScores(scoringMatch.id, {
        games: scoreInputs.map((g, i) => ({ gameNumber: i + 1, scoreParticipantOne: g.s1, scoreParticipantTwo: g.s2 })),
      });
      setScoringMatch(null);
      fetchBracket();
    } finally { setSaving(false); }
  };

  const getParticipantName = (m: KnockoutMatch, side: "one" | "two") => {
    if (side === "one") return m.participantOneBye ? "BYE" : (m.participantOne?.name ?? "TBD");
    return m.participantTwoBye ? "BYE" : (m.participantTwo?.name ?? "TBD");
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Knockout Bracket</h1>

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
        <Card>
          <CardBody className="flex flex-wrap gap-4 items-end">
            <Select label="Category" value={selectedCategoryId ?? ""}
              onChange={(e) => setSelectedCategoryId(+e.target.value)}
              options={selectedTournament.categories.map((c) => ({ value: c.id, label: c.category.replace(/_/g, " ") }))} />
            <label className="flex items-center gap-2 text-sm text-gray-700 cursor-pointer">
              <input type="checkbox" checked={thirdPlace} onChange={(e) => setThirdPlace(e.target.checked)}
                className="rounded text-primary-600" />
              3rd Place Match
            </label>
            <Button onClick={handleGenerate} loading={generating}>
              <RefreshCw className="w-4 h-4" /> Generate Bracket
            </Button>
          </CardBody>
        </Card>
      )}

      {podium && (
        <Card className="bg-gradient-to-r from-primary-50 to-primary-100 border-primary-200">
          <CardBody>
            <div className="flex items-center gap-3 mb-4">
              <Trophy className="w-6 h-6 text-primary-600" />
              <h2 className="font-bold text-primary-800 text-lg">Podium — {podium.categoryName.replace(/_/g, " ")}</h2>
            </div>
            <div className="flex gap-6">
              {[{ label: "🥇 1st", p: podium.first }, { label: "🥈 2nd", p: podium.second },
                ...(podium.third ? [{ label: "🥉 3rd", p: podium.third }] : [])].map(({ label, p }) => (
                <div key={label}>
                  <p className="text-xs text-primary-600 font-medium mb-1">{label}</p>
                  <p className="font-semibold text-gray-900">{p?.name}</p>
                  {p?.partnerName && <p className="text-xs text-gray-500">{p.partnerName}</p>}
                </div>
              ))}
            </div>
          </CardBody>
        </Card>
      )}

      {loading ? <Spinner /> : !bracket ? <EmptyState message="No bracket yet. Generate one above." /> : (
        <div className="space-y-6">
          {bracket.rounds.map((round) => (
            <div key={`${round.round}-${round.roundName}`}>
              <h2 className="text-lg font-semibold text-gray-800 mb-3">{round.roundName}</h2>
              <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-3">
                {round.matches.map((m) => (
                  <Card key={m.id} className={m.status === "COMPLETED" ? "border-primary-200" : ""}>
                    <CardBody className="py-3">
                      <div className="flex items-center justify-between mb-2">
                        <Badge status={m.status} />
                        {m.courtName && <span className="text-xs text-gray-400">{m.courtName}</span>}
                      </div>
                      <div className="space-y-2">
                        {(["one", "two"] as const).map((side) => (
                          <div key={side} className={`flex items-center justify-between px-3 py-2 rounded-lg
                            ${m.winner?.id === (side === "one" ? m.participantOne?.id : m.participantTwo?.id)
                              ? "bg-primary-50 border border-primary-200" : "bg-gray-50"}`}>
                            <span className={`text-sm font-medium ${(side === "one" ? m.participantOneBye : m.participantTwoBye) ? "text-gray-300" : "text-gray-900"}`}>
                              {getParticipantName(m, side)}
                            </span>
                            {m.winner?.id === (side === "one" ? m.participantOne?.id : m.participantTwo?.id) && (
                              <Trophy className="w-3.5 h-3.5 text-primary-500" />
                            )}
                          </div>
                        ))}
                      </div>
                      {m.status === "SCHEDULED" && !m.participantOneBye && !m.participantTwoBye
                        && m.participantOne && m.participantTwo && (
                        <Button size="sm" className="w-full mt-3"
                          onClick={() => { setScoringMatch(m); setScoreInputs([{ s1: 0, s2: 0 }]); }}>
                          Enter Scores
                        </Button>
                      )}
                    </CardBody>
                  </Card>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Score Modal */}
      {scoringMatch && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <Card className="w-full max-w-md">
            <CardHeader>
              <h2 className="font-semibold">Enter Scores</h2>
              <p className="text-sm text-gray-500 mt-1">
                {getParticipantName(scoringMatch, "one")} vs {getParticipantName(scoringMatch, "two")}
              </p>
            </CardHeader>
            <CardBody className="space-y-3">
              <div className="grid grid-cols-3 gap-2 text-xs font-medium text-gray-500">
                <span>Game</span>
                <span>{getParticipantName(scoringMatch, "one")}</span>
                <span>{getParticipantName(scoringMatch, "two")}</span>
              </div>
              {scoreInputs.map((g, i) => (
                <div key={i} className="grid grid-cols-3 gap-2 items-center">
                  <span className="text-sm text-gray-500">Game {i + 1}</span>
                  <input type="number" min={0} value={g.s1}
                    onChange={(e) => setScoreInputs(scoreInputs.map((s, idx) => idx === i ? { ...s, s1: +e.target.value } : s))}
                    className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500" />
                  <input type="number" min={0} value={g.s2}
                    onChange={(e) => setScoreInputs(scoreInputs.map((s, idx) => idx === i ? { ...s, s2: +e.target.value } : s))}
                    className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500" />
                </div>
              ))}
              {scoreInputs.length < 3 && (
                <Button variant="ghost" size="sm" onClick={() => setScoreInputs([...scoreInputs, { s1: 0, s2: 0 }])}>
                  + Add Game
                </Button>
              )}
              <div className="flex gap-2 justify-end pt-2">
                <Button variant="secondary" onClick={() => setScoringMatch(null)}>Cancel</Button>
                <Button onClick={handleSubmitScores} loading={saving}>Submit</Button>
              </div>
            </CardBody>
          </Card>
        </div>
      )}
    </div>
  );
}
