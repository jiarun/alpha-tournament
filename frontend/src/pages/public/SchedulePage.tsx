import { useState, useEffect } from "react";
import { getTournaments, getMatchesByTournament } from "../../api/services";
import type { Tournament, Match } from "../../types";
import { Card, Badge, Spinner, EmptyState } from "../../components/common/UI";
import { Trophy, MapPin } from "lucide-react";

export default function PublicSchedulePage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [matches, setMatches] = useState<Match[]>([]);
  const [loading, setLoading] = useState(false);
  const [filter, setFilter] = useState<string>("ALL");

  useEffect(() => {
    getTournaments().then((t) => { setTournaments(t); if (t.length > 0) selectTournament(t[0]); });
  }, []);

  const selectTournament = async (t: Tournament) => {
    setSelectedTournament(t);
    setLoading(true);
    try { setMatches(await getMatchesByTournament(t.id)); }
    finally { setLoading(false); }
  };

  const filtered = filter === "ALL" ? matches : matches.filter((m) => m.status === filter);
  const grouped = filtered.reduce((acc, m) => {
    const date = m.scheduledTime ? new Date(m.scheduledTime).toLocaleDateString() : "Unscheduled";
    if (!acc[date]) acc[date] = [];
    acc[date].push(m);
    return acc;
  }, {} as Record<string, Match[]>);

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-primary-700 text-white px-6 py-4 flex items-center gap-3">
        <Trophy className="w-6 h-6 text-primary-300" />
        <h1 className="text-xl font-bold">Alpha Tournament — Match Schedule</h1>
      </header>

      <div className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <div className="flex gap-2 flex-wrap">
          {tournaments.map((t) => (
            <button key={t.id} onClick={() => selectTournament(t)}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors
                ${selectedTournament?.id === t.id ? "bg-primary-600 text-white" : "bg-white border border-gray-200 text-gray-700 hover:bg-gray-50"}`}>
              {t.name}
            </button>
          ))}
        </div>

        <div className="flex gap-2">
          {["ALL", "SCHEDULED", "IN_PROGRESS", "COMPLETED"].map((s) => (
            <button key={s} onClick={() => setFilter(s)}
              className={`px-3 py-1.5 rounded-full text-xs font-medium transition-colors
                ${filter === s ? "bg-primary-600 text-white" : "bg-white border border-gray-200 text-gray-600 hover:bg-gray-50"}`}>
              {s.replace(/_/g, " ")}
            </button>
          ))}
        </div>

        {loading ? <Spinner /> : Object.keys(grouped).length === 0 ? <EmptyState message="No matches scheduled yet." /> : (
          Object.entries(grouped).map(([date, dayMatches]) => (
            <div key={date}>
              <h2 className="text-sm font-semibold text-gray-500 uppercase mb-3">{date}</h2>
              <div className="space-y-2">
                {dayMatches.map((m) => (
                  <Card key={m.id}>
                    <div className="px-4 py-3 flex items-center gap-4">
                      <div className="text-center min-w-[60px]">
                        <p className="text-xs text-gray-400">
                          {m.scheduledTime ? new Date(m.scheduledTime).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }) : "—"}
                        </p>
                      </div>
                      <div className="flex-1">
                        <p className="font-medium text-gray-900 text-sm">
                          {m.type === "SINGLES"
                            ? `${m.playerOne?.name} vs ${m.playerTwo?.name}`
                            : `${m.teamOne?.name} vs ${m.teamTwo?.name}`}
                        </p>
                        <div className="flex items-center gap-3 mt-1">
                          <span className="text-xs text-gray-400 flex items-center gap-1">
                            <MapPin className="w-3 h-3" /> {m.courtName ?? "TBD"}
                          </span>
                          <span className="text-xs text-gray-400">{m.categoryName.replace(/_/g, " ")}</span>
                          <span className="text-xs text-gray-400">{m.groupName}</span>
                        </div>
                      </div>
                      <Badge status={m.status} />
                    </div>
                  </Card>
                ))}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
