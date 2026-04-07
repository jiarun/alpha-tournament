import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { getTournaments, createTournament, updateTournamentStatus } from "../../api/services";
import type { Tournament } from "../../types";
import { Card, CardHeader, CardBody, Badge, Input, Select, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { Plus, ChevronRight, X } from "lucide-react";

const STATUS_OPTIONS = [
  { value: "DRAFT", label: "Draft" },
  { value: "REGISTRATION_OPEN", label: "Open Registration" },
  { value: "REGISTRATION_CLOSED", label: "Close Registration" },
  { value: "ONGOING", label: "Set Ongoing" },
  { value: "COMPLETED", label: "Complete" },
];

const CATEGORIES = [
  "MENS_SINGLES", "WOMENS_SINGLES", "MENS_DOUBLES", "WOMENS_DOUBLES", "MIXED_DOUBLES"
];

export default function TournamentsPage() {
  const navigate = useNavigate();
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({
    name: "", venue: "", startDate: "", endDate: "",
    categories: [{ category: "MENS_SINGLES", maxPlayers: 32 }],
  });
  const [saving, setSaving] = useState(false);

  useEffect(() => { fetchTournaments(); }, []);

  const fetchTournaments = async () => {
    try { setTournaments(await getTournaments()); }
    finally { setLoading(false); }
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await createTournament(form);
      setShowForm(false);
      setForm({ name: "", venue: "", startDate: "", endDate: "", categories: [{ category: "MENS_SINGLES", maxPlayers: 32 }] });
      fetchTournaments();
    } finally { setSaving(false); }
  };

  const addCategory = () =>
    setForm({ ...form, categories: [...form.categories, { category: "MENS_SINGLES", maxPlayers: 32 }] });

  const removeCategory = (i: number) =>
    setForm({ ...form, categories: form.categories.filter((_, idx) => idx !== i) });

  const updateCategory = (i: number, key: string, value: any) =>
    setForm({ ...form, categories: form.categories.map((c, idx) => idx === i ? { ...c, [key]: value } : c) });

  const handleStatusChange = async (id: number, status: string) => {
    await updateTournamentStatus(id, status);
    fetchTournaments();
  };

  if (loading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Tournaments</h1>
        <Button onClick={() => setShowForm(true)}><Plus className="w-4 h-4" /> New Tournament</Button>
      </div>

      {showForm && (
        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <h2 className="font-semibold text-gray-900">Create Tournament</h2>
              <button onClick={() => setShowForm(false)}><X className="w-5 h-5 text-gray-400" /></button>
            </div>
          </CardHeader>
          <CardBody>
            <form onSubmit={handleCreate} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <Input label="Tournament Name" value={form.name} required
                  onChange={(e) => setForm({ ...form, name: e.target.value })} />
                <Input label="Venue" value={form.venue} required
                  onChange={(e) => setForm({ ...form, venue: e.target.value })} />
                <Input label="Start Date" type="date" value={form.startDate} required
                  onChange={(e) => setForm({ ...form, startDate: e.target.value })} />
                <Input label="End Date" type="date" value={form.endDate} required
                  onChange={(e) => setForm({ ...form, endDate: e.target.value })} />
              </div>
              <div>
                <div className="flex items-center justify-between mb-2">
                  <label className="text-sm font-medium text-gray-700">Categories</label>
                  <Button type="button" variant="ghost" size="sm" onClick={addCategory}>
                    <Plus className="w-3 h-3" /> Add
                  </Button>
                </div>
                <div className="space-y-2">
                  {form.categories.map((cat, i) => (
                    <div key={i} className="flex gap-2 items-end">
                      <Select label="" value={cat.category}
                        onChange={(e) => updateCategory(i, "category", e.target.value)}
                        options={CATEGORIES.map((c) => ({ value: c, label: c.replace(/_/g, " ") }))}
                        className="flex-1" />
                      <Input label="" type="number" value={cat.maxPlayers} min={2}
                        onChange={(e) => updateCategory(i, "maxPlayers", +e.target.value)}
                        className="w-24" placeholder="Max" />
                      {form.categories.length > 1 && (
                        <button type="button" onClick={() => removeCategory(i)}
                          className="mb-0.5 p-2 text-red-400 hover:text-red-600">
                          <X className="w-4 h-4" />
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              </div>
              <div className="flex gap-2 justify-end">
                <Button type="button" variant="secondary" onClick={() => setShowForm(false)}>Cancel</Button>
                <Button type="submit" loading={saving}>Create Tournament</Button>
              </div>
            </form>
          </CardBody>
        </Card>
      )}

      {tournaments.length === 0 ? <EmptyState message="No tournaments yet. Create your first one!" /> : (
        <div className="grid gap-4">
          {tournaments.map((t) => (
            <Card key={t.id} className="hover:shadow-md transition-shadow">
              <CardBody className="flex items-center justify-between">
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-3 mb-1">
                    <h3 className="font-semibold text-gray-900">{t.name}</h3>
                    <Badge status={t.status} />
                  </div>
                  <p className="text-sm text-gray-500">{t.venue} · {t.startDate} → {t.endDate}</p>
                  <div className="flex flex-wrap gap-1 mt-2">
                    {t.categories.map((c) => (
                      <span key={c.id} className="text-xs bg-primary-50 text-primary-700 px-2 py-0.5 rounded-full">
                        {c.category.replace(/_/g, " ")} ({c.maxPlayers})
                      </span>
                    ))}
                  </div>
                </div>
                <div className="flex items-center gap-2 ml-4">
                  <Select label="" value={t.status}
                    onChange={(e) => handleStatusChange(t.id, e.target.value)}
                    options={STATUS_OPTIONS} className="text-xs" />
                  <button onClick={() => navigate(`/admin/tournament/${t.id}`)}
                    className="p-2 hover:bg-gray-100 rounded-lg">
                    <ChevronRight className="w-5 h-5 text-gray-400" />
                  </button>
                </div>
              </CardBody>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
