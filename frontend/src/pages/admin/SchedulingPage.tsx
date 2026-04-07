import { useState, useEffect } from "react";
import { getTournaments, getCourts, createCourt, allocateCourt, getMatchesByCategory, generateMatches } from "../../api/services";
import type { Tournament, Court, Match } from "../../types";
import { Card, CardHeader, CardBody, Input, Select, Badge, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { Plus, Calendar, X } from "lucide-react";

export default function SchedulingPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(null);
  const [courts, setCourts] = useState<Court[]>([]);
  const [matches, setMatches] = useState<Match[]>([]);
  const [loading, setLoading] = useState(false);
  const [showCourtForm, setShowCourtForm] = useState(false);
  const [courtName, setCourtName] = useState("");
  const [allocation, setAllocation] = useState({ courtsAllocated: 2, hoursPerDay: 8, matchDurationMins: 45 });
  const [generating, setGenerating] = useState(false);

  useEffect(() => {
    getTournaments().then((t) => { setTournaments(t); if (t.length > 0) selectTournament(t[0]); });
  }, []);

  const selectTournament = async (t: Tournament) => {
    setSelectedTournament(t);
    setCourts(await getCourts(t.id));
    if (t.categories.length > 0) setSelectedCategoryId(t.categories[0].id);
  };

  useEffect(() => {
    if (selectedCategoryId) fetchMatches();
  }, [selectedCategoryId]);

  const fetchMatches = async () => {
    if (!selectedCategoryId) return;
    setLoading(true);
    try { setMatches(await getMatchesByCategory(selectedCategoryId)); }
    finally { setLoading(false); }
  };

  const handleAddCourt = async (e: React.FormEvent) => {
    e.preventDefault();
    await createCourt({ name: courtName, tournamentId: selectedTournament!.id });
    setCourtName(""); setShowCourtForm(false);
    setCourts(await getCourts(selectedTournament!.id));
  };

  const handleAllocate = async () => {
    if (!selectedCategoryId) return;
    await allocateCourt({ tournamentCategoryId: selectedCategoryId, ...allocation });
    alert("Court allocation saved!");
  };

  const handleGenerate = async () => {
    if (!selectedCategoryId) return;
    setGenerating(true);
    try { setMatches(await generateMatches(selectedCategoryId)); }
    finally { setGenerating(false); }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Scheduling</h1>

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
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <h2 className="font-semibold">Courts</h2>
                <Button size="sm" onClick={() => setShowCourtForm(true)}><Plus className="w-3 h-3" /> Add</Button>
              </div>
            </CardHeader>
            <CardBody>
              {showCourtForm && (
                <form onSubmit={handleAddCourt} className="flex gap-2 mb-4">
                  <Input value={courtName} onChange={(e) => setCourtName(e.target.value)}
                    placeholder="Court name" required className="flex-1" />
                  <Button type="submit" size="sm">Add</Button>
                  <Button type="button" variant="ghost" size="sm" onClick={() => setShowCourtForm(false)}>
                    <X className="w-4 h-4" />
                  </Button>
                </form>
              )}
              {courts.length === 0 ? <EmptyState message="No courts added yet." /> : (
                <div className="flex flex-wrap gap-2">
                  {courts.map((c) => (
                    <span key={c.id} className="px-3 py-1.5 bg-primary-50 text-primary-700 rounded-lg text-sm font-medium">
                      {c.name}
                    </span>
                  ))}
                </div>
              )}
            </CardBody>
          </Card>

          <Card>
            <CardHeader><h2 className="font-semibold">Court Allocation</h2></CardHeader>
            <CardBody className="space-y-4">
              <Select label="Category" value={selectedCategoryId ?? ""}
                onChange={(e) => setSelectedCategoryId(+e.target.value)}
                options={selectedTournament.categories.map((c) => ({ value: c.id, label: c.category.replace(/_/g, " ") }))} />
              <div className="grid grid-cols-3 gap-3">
                <Input label="Courts" type="number" min={1} value={allocation.courtsAllocated}
                  onChange={(e) => setAllocation({ ...allocation, courtsAllocated: +e.target.value })} />
                <Input label="Hrs/Day" type="number" min={1} value={allocation.hoursPerDay}
                  onChange={(e) => setAllocation({ ...allocation, hoursPerDay: +e.target.value })} />
                <Input label="Min/Match" type="number" min={10} value={allocation.matchDurationMins}
                  onChange={(e) => setAllocation({ ...allocation, matchDurationMins: +e.target.value })} />
              </div>
              <Button onClick={handleAllocate} className="w-full">Save Allocation</Button>
            </CardBody>
          </Card>
        </div>
      )}

      {selectedCategoryId && (
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold text-gray-900">Matches</h2>
          <Button onClick={handleGenerate} loading={generating}>
            <Calendar className="w-4 h-4" /> Generate Schedule
          </Button>
        </div>
      )}

      {loading ? <Spinner /> : matches.length === 0 ? <EmptyState message="No matches scheduled yet." /> : (
        <Card>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 border-b border-gray-100">
                <tr>
                  {["#", "Group", "Players", "Court", "Time", "Status"].map((h) => (
                    <th key={h} className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {matches.map((m) => (
                  <tr key={m.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 text-gray-500">{m.matchNumber}</td>
                    <td className="px-4 py-3 text-gray-600">{m.groupName}</td>
                    <td className="px-4 py-3 font-medium">
                      {m.type === "SINGLES"
                        ? `${m.playerOne?.name} vs ${m.playerTwo?.name}`
                        : `${m.teamOne?.name} vs ${m.teamTwo?.name}`}
                    </td>
                    <td className="px-4 py-3 text-gray-500">{m.courtName ?? "—"}</td>
                    <td className="px-4 py-3 text-gray-500">
                      {m.scheduledTime ? new Date(m.scheduledTime).toLocaleString() : "—"}
                    </td>
                    <td className="px-4 py-3"><Badge status={m.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}
    </div>
  );
}
