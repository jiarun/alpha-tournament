import { useState, useEffect } from "react";
import { getTournaments, getPlayers, getRegistrations, registerSingles, registerDoubles, cancelSingles, cancelDoubles } from "../../api/services";
import type { Tournament, Player, Registration } from "../../types";
import { Card, CardHeader, CardBody, Select, Badge, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { Plus, Trash2, X } from "lucide-react";

const DOUBLES_CATS = ["MENS_DOUBLES", "WOMENS_DOUBLES", "MIXED_DOUBLES"];

export default function RegistrationsPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [players, setPlayers] = useState<Player[]>([]);
  const [registrations, setRegistrations] = useState<Registration[]>([]);
  const [selectedTournament, setSelectedTournament] = useState<Tournament | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({ categoryId: "", playerId: "", playerOneId: "", playerTwoId: "", teamName: "" });

  useEffect(() => {
    Promise.all([getTournaments(), getPlayers()]).then(([t, p]) => {
      setTournaments(t); setPlayers(p);
      if (t.length > 0) selectTournament(t[0]);
    });
  }, []);

  const selectTournament = async (t: Tournament) => {
    setSelectedTournament(t);
    setLoading(true);
    try { setRegistrations(await getRegistrations(t.id)); }
    finally { setLoading(false); }
  };

  const selectedCategory = selectedTournament?.categories.find((c) => c.id === +form.categoryId);
  const isDoubles = selectedCategory ? DOUBLES_CATS.includes(selectedCategory.category) : false;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (isDoubles) {
        await registerDoubles({ playerOneId: +form.playerOneId, playerTwoId: +form.playerTwoId, tournamentCategoryId: +form.categoryId, teamName: form.teamName });
      } else {
        await registerSingles({ playerId: +form.playerId, tournamentCategoryId: +form.categoryId });
      }
      setShowForm(false);
      setRegistrations(await getRegistrations(selectedTournament!.id));
    } finally { setSaving(false); }
  };

  const handleCancel = async (r: Registration) => {
    if (!confirm("Cancel this registration?")) return;
    if (r.type === "SINGLES") await cancelSingles(r.id);
    else await cancelDoubles(r.id);
    setRegistrations(await getRegistrations(selectedTournament!.id));
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Registrations</h1>
        {selectedTournament && (
          <Button onClick={() => setShowForm(true)}><Plus className="w-4 h-4" /> Register</Button>
        )}
      </div>

      <div className="flex gap-2 flex-wrap">
        {tournaments.map((t) => (
          <button key={t.id} onClick={() => selectTournament(t)}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors
              ${selectedTournament?.id === t.id ? "bg-primary-600 text-white" : "bg-white border border-gray-200 text-gray-700 hover:bg-gray-50"}`}>
            {t.name}
          </button>
        ))}
      </div>

      {showForm && selectedTournament && (
        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <h2 className="font-semibold">Register Player</h2>
              <button onClick={() => setShowForm(false)}><X className="w-5 h-5 text-gray-400" /></button>
            </div>
          </CardHeader>
          <CardBody>
            <form onSubmit={handleSubmit} className="space-y-4">
              <Select label="Category" value={form.categoryId} required
                onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
                options={[{ value: "", label: "Select category" },
                  ...selectedTournament.categories.map((c) => ({ value: c.id, label: c.category.replace(/_/g, " ") }))]} />
              {form.categoryId && !isDoubles && (
                <Select label="Player" value={form.playerId} required
                  onChange={(e) => setForm({ ...form, playerId: e.target.value })}
                  options={[{ value: "", label: "Select player" },
                    ...players.map((p) => ({ value: p.id, label: p.fullName }))]} />
              )}
              {form.categoryId && isDoubles && (<>
                <Select label="Player 1" value={form.playerOneId} required
                  onChange={(e) => setForm({ ...form, playerOneId: e.target.value })}
                  options={[{ value: "", label: "Select player 1" },
                    ...players.map((p) => ({ value: p.id, label: p.fullName }))]} />
                <Select label="Player 2" value={form.playerTwoId} required
                  onChange={(e) => setForm({ ...form, playerTwoId: e.target.value })}
                  options={[{ value: "", label: "Select player 2" },
                    ...players.filter((p) => p.id !== +form.playerOneId).map((p) => ({ value: p.id, label: p.fullName }))]} />
                <div className="flex flex-col gap-1">
                  <label className="text-sm font-medium text-gray-700">Team Name (optional)</label>
                  <input value={form.teamName} onChange={(e) => setForm({ ...form, teamName: e.target.value })}
                    className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500" />
                </div>
              </>)}
              <div className="flex gap-2 justify-end">
                <Button type="button" variant="secondary" onClick={() => setShowForm(false)}>Cancel</Button>
                <Button type="submit" loading={saving}>Register</Button>
              </div>
            </form>
          </CardBody>
        </Card>
      )}

      {loading ? <Spinner /> : registrations.length === 0 ? <EmptyState message="No registrations yet." /> : (
        <Card>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 border-b border-gray-100">
                <tr>
                  {["Type", "Category", "Player(s)", "Status", ""].map((h) => (
                    <th key={h} className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {registrations.map((r) => (
                  <tr key={`${r.type}-${r.id}`} className="hover:bg-gray-50">
                    <td className="px-4 py-3"><span className="text-xs bg-gray-100 px-2 py-0.5 rounded">{r.type}</span></td>
                    <td className="px-4 py-3 text-gray-600">{r.category.replace(/_/g, " ")}</td>
                    <td className="px-4 py-3 font-medium">
                      {r.type === "SINGLES" ? r.player?.fullName : `${r.playerOne?.fullName} / ${r.playerTwo?.fullName}`}
                    </td>
                    <td className="px-4 py-3"><Badge status={r.status} /></td>
                    <td className="px-4 py-3">
                      <button onClick={() => handleCancel(r)} className="text-red-400 hover:text-red-600 p-1">
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </td>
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
