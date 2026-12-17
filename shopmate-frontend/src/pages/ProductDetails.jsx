import { useEffect, useState } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import { ArrowLeft, ShoppingCart, Star, ShieldCheck, Truck } from "lucide-react";
import { getProduct } from "../api/products";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";
import Loading from "../components/Loading";

export default function ProductDetails() {
  const { id } = useParams(); const navigate = useNavigate();
  const [product, setProduct] = useState(null); const [loading, setLoading] = useState(true); const [qty, setQty] = useState(1);
  const { addItem } = useCart(); const { user } = useAuth();
  useEffect(() => { getProduct(id).then(setProduct).catch(() => setProduct(null)).finally(() => setLoading(false)); }, [id]);
  if (loading) return <Loading/>;
  if (!product) return <div className="empty-state"><h2>Product unavailable</h2><Link to="/">Back to shop</Link></div>;
  const name = product.name || product.title; const price = product.discountPrice ?? product.price ?? 0;
  return <section className="details-page"><Link to="/" className="back-link"><ArrowLeft size={16}/> Back to products</Link><div className="details-grid"><div className="details-image"><img src={product.imageUrl || product.image || "https://placehold.co/700x600?text=ShopMate"} alt={name}/></div><div className="details-copy"><span className="product-category">{product.category?.name || product.category || product.brand}</span><h1>{name}</h1>{product.rating != null && <div className="rating"><Star size={16} fill="currentColor"/> {product.rating} rating</div>}<div className="details-price">₹{Number(price).toLocaleString("en-IN")}{product.discountPrice && product.price > product.discountPrice && <del>₹{Number(product.price).toLocaleString("en-IN")}</del>}</div><p>{product.description || "A great choice from the ShopMate collection."}</p><div className="stock-line">{Number(product.stockQuantity ?? product.stock ?? 0) > 0 ? "In stock" : "Availability subject to confirmation"}</div><div className="buy-row"><div className="quantity"><button onClick={() => setQty(Math.max(1, qty - 1))}>−</button><span>{qty}</span><button onClick={() => setQty(qty + 1)}>+</button></div><button className="primary-btn" onClick={async () => { if (!user) return navigate("/login"); try { await addItem(id, qty); navigate("/cart"); } catch { alert("Unable to add item to cart."); } }}><ShoppingCart size={17}/> Add to cart</button></div><div className="trust-row"><span><ShieldCheck size={17}/> Secure checkout</span><span><Truck size={17}/> Order tracking</span></div></div></div></section>;
}