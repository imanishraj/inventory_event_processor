import { useState, useEffect, useCallback } from "react";
import { fetchInventory, fetchEvents, fetchStats, fetchLowStock, publishEvent } from "./api";
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell
} from "recharts";

const POLL_INTERVAL = 5000;

function StatCard({ label, value, accent }) {
  return (
    <div style={{
      background: "#1e1e2e", borderRadius: 12, padding: "20px 24px",
      borderLeft: `4px solid ${accent}`, minWidth: 160, flex: 1
    }}>
      <div style={{ color: "#888", fontSize: 12, marginBottom: 6, textTransform: "uppercase", letterSpacing: 1 }}>{label}</div>
      <div style={{ color: "#fff", fontSize: 32, fontWeight: 700 }}>{value}</div>
    </div>
  );
}

function StatusBadge({ status }) {
  const colors = { OK: "#22c55e", LOW: "#f59e0b", CRITICAL: "#ef4444" };
  return (
    <span style={{
      background: colors[status] + "22", color: colors[status],
      padding: "2px 10px", borderRadius: 20, fontSize: 12, fontWeight: 600
    }}>{status}</span>
  );
}

export default function App() {
  const [inventory, setInventory] = useState([]);
  const [events, setEvents]       = useState([]);
  const [stats, setStats]         = useState(null);
  const [lowStock, setLowStock]   = useState([]);
  const [form, setForm]           = useState({ sku: "SKU-001", eventType: "STOCK_IN", quantity: 10, source: "dashboard" });
  const [submitting, setSubmitting] = useState(false);
  const [lastRefresh, setLastRefresh] = useState(null);
  const [tab, setTab]             = useState("inventory");

  const loadAll = useCallback(async () => {
    const [inv, evts, st, ls] = await Promise.all([
      fetchInventory(), fetchEvents(), fetchStats(), fetchLowStock()
    ]);
    setInventory(inv);
    setEvents(evts);
    setStats(st);
    setLowStock(ls);
    setLastRefresh(new Date().toLocaleTimeString());
  }, []);

  // initial load
  useEffect(() => { loadAll(); }, [loadAll]);

  // poll every 5s
  useEffect(() => {
    const id = setInterval(loadAll, POLL_INTERVAL);
    return () => clearInterval(id);   // cleanup on unmount
  }, [loadAll]);

  async function handlePublish(e) {
    e.preventDefault();
    setSubmitting(true);
    await publishEvent({ ...form, quantity: parseInt(form.quantity) });
    setTimeout(() => { loadAll(); setSubmitting(false); }, 2500); // wait for processor
  }

  const chartData = inventory.map(i => ({
    name: i.productName.split(" ")[0],   // first word fits better in chart
    stock: i.stockLevel,
    reorder: i.reorderPoint,
  }));

  return (
    <div style={{ background: "#13131f", minHeight: "100vh", color: "#e2e2f0", fontFamily: "system-ui, sans-serif", padding: "32px 40px" }}>

      {/* Header */}
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 32 }}>
        <div>
          <h1 style={{ margin: 0, fontSize: 24, fontWeight: 700, color: "#fff" }}>
            📦 Inventory Event Processor
          </h1>
          <p style={{ margin: "4px 0 0", color: "#666", fontSize: 13 }}>
            Live dashboard · refreshes every 5s · last updated {lastRefresh ?? "…"}
          </p>
        </div>
        <button onClick={loadAll} style={{
          background: "#6366f1", color: "#fff", border: "none", borderRadius: 8,
          padding: "8px 18px", cursor: "pointer", fontWeight: 600
        }}>↻ Refresh</button>
      </div>

      {/* Stat cards */}
      {stats && (
        <div style={{ display: "flex", gap: 16, marginBottom: 32, flexWrap: "wrap" }}>
          <StatCard label="Total Products"     value={stats.totalProducts}    accent="#6366f1" />
          <StatCard label="Low Stock Alerts"   value={stats.lowStockCount}    accent="#f59e0b" />
          <StatCard label="Events Today"       value={stats.totalEventsToday} accent="#22c55e" />
          <StatCard label="Queue Size"         value={stats.queueSize}        accent="#06b6d4" />
        </div>
      )}

      {/* Stock chart */}
      <div style={{ background: "#1e1e2e", borderRadius: 12, padding: 24, marginBottom: 32 }}>
        <h2 style={{ margin: "0 0 20px", fontSize: 15, fontWeight: 600, color: "#aaa", textTransform: "uppercase", letterSpacing: 1 }}>
          Stock Levels
        </h2>
        <ResponsiveContainer width="100%" height={220}>
          <BarChart data={chartData} margin={{ top: 0, right: 0, left: -20, bottom: 0 }}>
            <XAxis dataKey="name" tick={{ fill: "#666", fontSize: 12 }} axisLine={false} tickLine={false} />
            <YAxis tick={{ fill: "#666", fontSize: 12 }} axisLine={false} tickLine={false} />
            <Tooltip
              contentStyle={{ background: "#2a2a3e", border: "none", borderRadius: 8, color: "#fff" }}
              cursor={{ fill: "#ffffff08" }}
            />
            <Bar dataKey="stock" radius={[6, 6, 0, 0]} name="Stock">
              {chartData.map((entry, i) => (
                <Cell key={i} fill={entry.stock <= entry.reorder ? "#f59e0b" : "#6366f1"} />
              ))}
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* Main content: tabs + publish form */}
      <div style={{ display: "grid", gridTemplateColumns: "1fr 340px", gap: 24, alignItems: "start" }}>

        {/* Left: tabs */}
        <div style={{ background: "#1e1e2e", borderRadius: 12, padding: 24 }}>
          <div style={{ display: "flex", gap: 8, marginBottom: 20 }}>
            {["inventory", "events", "lowstock"].map(t => (
              <button key={t} onClick={() => setTab(t)} style={{
                padding: "6px 16px", borderRadius: 8, border: "none", cursor: "pointer", fontWeight: 600, fontSize: 13,
                background: tab === t ? "#6366f1" : "#2a2a3e", color: tab === t ? "#fff" : "#888"
              }}>
                {t === "inventory" ? "All Inventory" : t === "events" ? "Recent Events" : "⚠ Low Stock"}
              </button>
            ))}
          </div>

          {/* Inventory tab */}
          {tab === "inventory" && (
            <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 14 }}>
              <thead>
                <tr style={{ color: "#555", fontSize: 12, textTransform: "uppercase" }}>
                  {["SKU", "Product", "Stock", "Reorder At", "Status"].map(h => (
                    <th key={h} style={{ textAlign: "left", padding: "0 12px 12px 0", fontWeight: 500 }}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {inventory.map(item => (
                  <tr key={item.sku} style={{ borderTop: "1px solid #2a2a3e" }}>
                    <td style={{ padding: "12px 12px 12px 0", color: "#6366f1", fontWeight: 600 }}>{item.sku}</td>
                    <td style={{ padding: "12px 12px 12px 0" }}>{item.productName}</td>
                    <td style={{ padding: "12px 12px 12px 0", fontWeight: 700 }}>{item.stockLevel}</td>
                    <td style={{ padding: "12px 12px 12px 0", color: "#666" }}>{item.reorderPoint}</td>
                    <td style={{ padding: "12px 0" }}><StatusBadge status={item.stockStatus} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}

          {/* Events tab */}
          {tab === "events" && (
            <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 14 }}>
              <thead>
                <tr style={{ color: "#555", fontSize: 12, textTransform: "uppercase" }}>
                  {["SKU", "Product", "Type", "Qty", "Source", "Time"].map(h => (
                    <th key={h} style={{ textAlign: "left", padding: "0 12px 12px 0", fontWeight: 500 }}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {events.map(ev => (
                  <tr key={ev.id} style={{ borderTop: "1px solid #2a2a3e" }}>
                    <td style={{ padding: "12px 12px 12px 0", color: "#6366f1", fontWeight: 600 }}>{ev.sku}</td>
                    <td style={{ padding: "12px 12px 12px 0" }}>{ev.productName}</td>
                    <td style={{ padding: "12px 12px 12px 0" }}>
                      <span style={{
                        color: ev.eventType === "STOCK_IN" ? "#22c55e" : ev.eventType === "STOCK_OUT" ? "#ef4444" : "#f59e0b",
                        fontWeight: 600, fontSize: 12
                      }}>{ev.eventType}</span>
                    </td>
                    <td style={{ padding: "12px 12px 12px 0", fontWeight: 700 }}>{ev.quantity}</td>
                    <td style={{ padding: "12px 12px 12px 0", color: "#666" }}>{ev.source}</td>
                    <td style={{ padding: "12px 0", color: "#555", fontSize: 12 }}>
                      {new Date(ev.occurredAt).toLocaleTimeString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}

          {/* Low stock tab */}
          {tab === "lowstock" && (
            lowStock.length === 0
              ? <p style={{ color: "#666" }}>All items are well stocked ✓</p>
              : <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 14 }}>
                  <thead>
                    <tr style={{ color: "#555", fontSize: 12, textTransform: "uppercase" }}>
                      {["SKU", "Product", "Stock", "Reorder At", "Status"].map(h => (
                        <th key={h} style={{ textAlign: "left", padding: "0 12px 12px 0", fontWeight: 500 }}>{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {lowStock.map(item => (
                      <tr key={item.sku} style={{ borderTop: "1px solid #2a2a3e" }}>
                        <td style={{ padding: "12px 12px 12px 0", color: "#f59e0b", fontWeight: 600 }}>{item.sku}</td>
                        <td style={{ padding: "12px 12px 12px 0" }}>{item.productName}</td>
                        <td style={{ padding: "12px 12px 12px 0", fontWeight: 700, color: "#f59e0b" }}>{item.stockLevel}</td>
                        <td style={{ padding: "12px 12px 12px 0", color: "#666" }}>{item.reorderPoint}</td>
                        <td style={{ padding: "12px 0" }}><StatusBadge status={item.stockStatus} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
          )}
        </div>

        {/* Right: publish event form */}
        <div style={{ background: "#1e1e2e", borderRadius: 12, padding: 24 }}>
          <h2 style={{ margin: "0 0 20px", fontSize: 15, fontWeight: 600, color: "#aaa", textTransform: "uppercase", letterSpacing: 1 }}>
            Publish Event
          </h2>
          <form onSubmit={handlePublish} style={{ display: "flex", flexDirection: "column", gap: 14 }}>
            {[
              { label: "SKU", key: "sku", type: "text" },
              { label: "Quantity", key: "quantity", type: "number" },
              { label: "Source", key: "source", type: "text" },
            ].map(({ label, key, type }) => (
              <label key={key} style={{ display: "flex", flexDirection: "column", gap: 6, fontSize: 13, color: "#888" }}>
                {label}
                <input
                  type={type} value={form[key]}
                  onChange={e => setForm(f => ({ ...f, [key]: e.target.value }))}
                  style={{
                    background: "#13131f", border: "1px solid #2a2a3e", borderRadius: 8,
                    padding: "8px 12px", color: "#fff", fontSize: 14, outline: "none"
                  }}
                />
              </label>
            ))}
            <label style={{ display: "flex", flexDirection: "column", gap: 6, fontSize: 13, color: "#888" }}>
              Event Type
              <select
                value={form.eventType}
                onChange={e => setForm(f => ({ ...f, eventType: e.target.value }))}
                style={{
                  background: "#13131f", border: "1px solid #2a2a3e", borderRadius: 8,
                  padding: "8px 12px", color: "#fff", fontSize: 14, outline: "none"
                }}
              >
                <option>STOCK_IN</option>
                <option>STOCK_OUT</option>
                <option>ADJUSTMENT</option>
              </select>
            </label>
            <button type="submit" disabled={submitting} style={{
              background: submitting ? "#3a3a5e" : "#6366f1", color: "#fff", border: "none",
              borderRadius: 8, padding: "10px", fontWeight: 700, fontSize: 14,
              cursor: submitting ? "not-allowed" : "pointer", marginTop: 4
            }}>
              {submitting ? "Processing…" : "Publish Event"}
            </button>
            {submitting && (
              <p style={{ color: "#666", fontSize: 12, margin: 0, textAlign: "center" }}>
                Waiting for processor to consume event…
              </p>
            )}
          </form>
        </div>
      </div>
    </div>
  );
}