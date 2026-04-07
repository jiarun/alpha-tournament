import { useState, useEffect } from "react";
import { getTournaments, getStandingsByCategory } from "../../api/services";
import type { Tournament, GroupStandingResponse } from "../../types";
import { Card, CardHeader, Spinner, EmptyState } from "../../components/common/UI";
import { Trophy } from "lucide-react";

export default function PublicStandingsPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(null);
  const [standings, setStandings] = useState<GroupStandingResponse[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    getTournaments().then((ts) => { setTournaments(ts); if (ts.length > 0) selectTournament(ts[0]); });
  }, []);

  const selectTournament = (t: Tournament) => {
    setSelectedTournament(t);
    if (t.categories.length > 0) selectCategory(t, t.categories[0].id);
  };

  const selectCategory = async (_t: Tournament, categoryId: number) => {
    setSelectedCategoryId(categoryId);
    setLoading(true);
    try { setStandings(await getStandingsByCategory(categoryId)); }
    finally { setLoading(false); }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-primary-700 text-white px-6 py-4 flex items-center gap-3">
        <Trophy className="w-6 h-6 text-primary-300" />
        <h1 className="text-xl font-bold">Alpha Tournament — Live Standings</h1>
      </header>

      <div className="max-w-5xl mx-auto px-4 py-6 space-y-6">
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
          <div className="flex gap-2 flex-wrap">
            {selectedTournament.categories.map((c) => (
              <button key={c.id} onClick={() => selectCategory(selectedTournament, c.id)}
                className={`px-3 py-1.5 rounded-full text-xs font-medium transition-colors
                  ${selectedCategoryId === c.id ? "bg-primary-100 text-primary-700 border border-primary-300" : "bg-white border border-gray-200 text-gray-600 hover:bg-gray-50"}`}>
                {c.category.replace(/_/g, " ")}
              </button>
            ))}
          </div>
        )}

        {loading ? <Spinner /> : standings.length === 0 ? <EmptyState message="No standings available yet." /> : (
          <div className="grid gap-6">
            {standings.map((group) => (
              <Card key={group.groupId}>
                <CardHeader>
                  <h2 className="font-semibold text-gray-900">{group.groupName}</h2>
                </CardHeader>
                <div className="overflow-x-auto">
                  <table className="w-full text-sm">
                    <thead className="bg-gray-50 border-b border-gray-100">
                      <tr>
                        {["#", "Player / Team", "P", "W", "L", "GW", "GL", "Pts+", "Pts-", "G.Ratio"].map((h) => (
                          <th key={h} className="text-center px-3 py-2 text-xs font-medium text-gray-500 first:text-left">{h}</th>
                        ))}
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-50">
                      {group.standings.map((s) => (
                        <tr key={s.id} className={`hover:bg-gray-50 ${s.advanced ? "bg-green-50" : ""}`}>
                          <td className="px-3 py-3 text-gray-500 text-center">{s.rank}</td>
                          <td className="px-3 py-3">
                            <p className="font-medium text-gray-900">
                              {s.type === "SINGLES" ? s.playerName : s.teamName}
                            </p>
                            {s.type === "SINGLES" && s.clubName && <p className="text-xs text-gray-400">{s.clubName}</p>}
                            {s.type === "DOUBLES" && <p className="text-xs text-gray-400">{s.playerOneName} / {s.playerTwoName}</p>}
                            {s.advanced && <span className="text-xs text-green-600 font-medium">✓ Advanced</span>}
                          </td>
                          {[s.matchesPlayed, s.wins, s.losses, s.gamesWon, s.gamesLost, s.pointsScored, s.pointsConceded].map((v, i) => (
                            <td key={i} className="px-3 py-3 text-center text-gray-600">{v}</td>
                          ))}
                          <td className="px-3 py-3 text-center text-gray-600">{s.gameRatio.toFixed(2)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
