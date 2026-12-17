import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { PackageCheck, Truck } from "lucide-react";
import { getMyOrders, trackOrder } from "../api/orders";
import { useAuth } from "../context/AuthContext";

export default function Orders() {
  const { user } = useAuth(); const [orders, setOrders] = useState([]); const [error, setError] = useState(""); const [tracking, setTracking] = useState({});
  useEffect(() => { if (user) getMyOrders().then((d) => setOrders(Array.isArray(d) ? d : d.content || d.orders || [])).catch(() => setError("Could not load orders. Check your backend endpoint.")); }, [user]);
  if (!user) return <div className="empty-state"><PackageCheck size={38}/><h2>Sign in to view orders</h2><Link className="primary-btn" to="/login">Sign in</Link></div>;
  return <section className="orders-page"><span className="eyebrow">YOUR SHOPPING HISTORY</span><h2>My orders</h2>{error && <div className="error-state">{error}</div>}{!error && !orders.length && <div className="empty-state"><PackageCheck size={38}/><h3>No orders yet</h3><p>Your placed orders will appear here.</p><Link to="/" className="primary-btn">Start shopping</Link></div>}<div className="order-list">{orders.map((o) => <article className="order-card" key={o.id || o.orderId}><div className="order-top"><div><b>Order #{o.id || o.orderId}</b><small>{o.createdAt || o.orderDate || ""}</small></div><span className="status-pill">{o.status || "Placed"}</span></div><div className="order-bottom"><b>₹{Number(o.totalAmount || o.total || 0).toLocaleString("en-IN")}</b><button className="outline-btn" onClick={async () => { const id = o.id || o.orderId; try { const d = await trackOrder(id); setTracking((t) => ({ ...t, [id]: JSON.stringify(d, null, 2) })); } catch { setTracking((t) => ({ ...t, [id]: "Tracking information is currently unavailable." })); } }}><Truck size={15}/> Track order</button></div>{tracking[o.id || o.orderId] && <pre className="tracking-result">{tracking[o.id || o.orderId]}</pre>}</article>)}</div></section>;
}