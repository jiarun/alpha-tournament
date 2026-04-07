import type { Tournament, Group } from "../../types";
import { useState, useEffect } from "react";
import { getTournaments, getGroups, generateGroups, clearGroups, moveGroupEntry } from "../../api/services";
import { Card, CardHeader, CardBody, Select, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { RefreshCw, Trash2 } from "lucide-react";

export default function GroupsPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(null);
  const [groups, setGroups] = useState<Group[]>([]);
  const [loading, setLoading] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [genForm, setGenForm] = useState({ format: "ROUND_ROBIN", groupSize: 4 });

  useEffect(() => {
    getTournaments().then((t) => { setTournaments(t); if (t.length > 0) setSelectedTournament(t[0]); });
  }, []);

  useEffect(() => {
    if (selectedTournament?.categories.length) {
      setSelectedCategoryId(selectedTournament.categories[0].id);
    }
  }, [selectedTournament]);

  useEffect(() => {
    if (selectedCategoryId) fetchGroups();
  }, [selectedCategoryId]);

  const fetchGroups = async () => {
    if (!selectedCategoryId) return;
    setLoading(true);
    try { setGroups(await getGroups(selectedCategoryId)); }
    finally { setLoading(false); }
  };

  const handleGenerate = async () => {
    if (!selectedCategoryId) return;
    setGenerating(true);
    try { setGroups(await generateGroups(selectedCategoryId, genForm)); }
    finally { setGenerating(false); }
  };

  const handleClear = async () => {
    if (!selectedCategoryId || !confirm("Clear all groups?")) return;
    await clearGroups(selectedCategoryId);
    setGroups([]);
  };

  const handleMove = async (entryId: number, targetGroupId: number) => {
    try { await moveGroupEntry(entryId, { targetGroupId }); fetchGroups(); }
    catch {}
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Group Fixing</h1>

      <div className="flex gap-2 flex-wrap">
        {tournaments.map((t) => (
          <button key={t.id} onClick={() => setSelectedTournament(t)}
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
            <Select label="Format" value={genForm.format}
              onChange={(e) => setGenForm({ ...genForm, format: e.target.value })}
              options={[{ value: "ROUND_ROBIN", label: "Round Robin" }, { value: "KNOCKOUT", label: "Knockout" }]} />
            <div className="flex flex-col gap-1">
              <label className="text-sm font-medium text-gray-700">Group Size</label>
              <input type="number" min={2} value={genForm.groupSize}
                onChange={(e) => setGenForm({ ...genForm, groupSize: +e.target.value })}
                className="border border-gray-300 rounded-lg px-3 py-2 text-sm w-24 focus:outline-none focus:ring-2 focus:ring-primary-500" />
            </div>
            <Button onClick={handleGenerate} loading={generating}>
              <RefreshCw className="w-4 h-4" /> Generate Groups
            </Button>
            {groups.length > 0 && (
              <Button variant="danger" onClick={handleClear}><Trash2 className="w-4 h-4" /> Clear</Button>
            )}
          </CardBody>
        </Card>
      )}

      {loading ? <Spinner /> : groups.length === 0 ? <EmptyState message="No groups yet. Generate groups above." /> : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {groups.map((group) => (
            <Card key={group.id}>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <h3 className="font-semibold text-gray-900">{group.name}</h3>
                  <span className="text-xs bg-primary-50 text-primary-700 px-2 py-0.5 rounded-full">{group.format}</span>
                </div>
              </CardHeader>
              <CardBody className="p-0">
                <ul className="divide-y divide-gray-50">
                  {group.entries.map((entry) => (
                    <li key={entry.id} className="px-4 py-3 flex items-center justify-between">
                      <div>
                        <p className="text-sm font-medium text-gray-900">
                          {entry.type === "SINGLES" ? entry.playerName : entry.teamName ?? `${entry.playerOneName} / ${entry.playerTwoName}`}
                        </p>
                        {entry.clubName && <p className="text-xs text-gray-400">{entry.clubName}</p>}
                      </div>
                      <div className="flex items-center gap-2">
                        <span className="text-xs text-gray-400">#{entry.seedNumber}</span>
                        <Select label="" value=""
                          onChange={(e) => e.target.value && handleMove(entry.id, +e.target.value)}
                          options={[{ value: "", label: "Move to..." },
                            ...groups.filter((g) => g.id !== group.id).map((g) => ({ value: g.id, label: g.name }))]}
                          className="text-xs py-1" />
                      </div>
                    </li>
                  ))}
                </ul>
              </CardBody>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
