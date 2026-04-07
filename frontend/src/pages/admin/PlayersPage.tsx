import { useState, useEffect } from "react";
import { getPlayers, createPlayer } from "../../api/services";
import type { Player } from "../../types";
import { Card, CardHeader, CardBody, Input, Select, Spinner, EmptyState } from "../../components/common/UI";
import Button from "../../components/common/Button";
import { Plus, X, User } from "lucide-react";

export default function PlayersPage() {
  const [players, setPlayers] = useState<Player[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    fullName: "", dateOfBirth: "", gender: "MALE",
    email: "", contactNumber: "", clubName: "",
  });

  useEffect(() => { fetchPlayers(); }, []);

  const fetchPlayers = async () => {
    try { setPlayers(await getPlayers()); }
    finally { setLoading(false); }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await createPlayer(form);
      setShowForm(false);
      setForm({ fullName: "", dateOfBirth: "", gender: "MALE", email: "", contactNumber: "", clubName: "" });
      fetchPlayers();
    } finally { setSaving(false); }
  };

  if (loading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Players</h1>
        <Button onClick={() => setShowForm(true)}><Plus className="w-4 h-4" /> Add Player</Button>
      </div>

      {showForm && (
        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <h2 className="font-semibold">Add Player</h2>
              <button onClick={() => setShowForm(false)}><X className="w-5 h-5 text-gray-400" /></button>
            </div>
          </CardHeader>
          <CardBody>
            <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <Input label="Full Name" value={form.fullName} required
                onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
              <Input label="Date of Birth" type="date" value={form.dateOfBirth} required
                onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })} />
              <Select label="Gender" value={form.gender}
                onChange={(e) => setForm({ ...form, gender: e.target.value })}
                options={[{ value: "MALE", label: "Male" }, { value: "FEMALE", label: "Female" }]} />
              <Input label="Email" type="email" value={form.email} required
                onChange={(e) => setForm({ ...form, email: e.target.value })} />
              <Input label="Contact Number" value={form.contactNumber} required
                onChange={(e) => setForm({ ...form, contactNumber: e.target.value })} />
              <Input label="Club Name (optional)" value={form.clubName}
                onChange={(e) => setForm({ ...form, clubName: e.target.value })} />
              <div className="md:col-span-2 flex gap-2 justify-end">
                <Button type="button" variant="secondary" onClick={() => setShowForm(false)}>Cancel</Button>
                <Button type="submit" loading={saving}>Add Player</Button>
              </div>
            </form>
          </CardBody>
        </Card>
      )}

      {players.length === 0 ? <EmptyState message="No players yet." /> : (
        <Card>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 border-b border-gray-100">
                <tr>
                  {["Name", "Gender", "DOB", "Email", "Contact", "Club"].map((h) => (
                    <th key={h} className="text-left px-4 py-3 text-xs font-medium text-gray-500 uppercase">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {players.map((p) => (
                  <tr key={p.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 font-medium flex items-center gap-2">
                      <div className="w-7 h-7 bg-primary-100 rounded-full flex items-center justify-center">
                        <User className="w-3.5 h-3.5 text-primary-600" />
                      </div>
                      {p.fullName}
                    </td>
                    <td className="px-4 py-3 text-gray-500">{p.gender}</td>
                    <td className="px-4 py-3 text-gray-500">{p.dateOfBirth}</td>
                    <td className="px-4 py-3 text-gray-500">{p.email}</td>
                    <td className="px-4 py-3 text-gray-500">{p.contactNumber}</td>
                    <td className="px-4 py-3 text-gray-500">{p.clubName ?? "—"}</td>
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
