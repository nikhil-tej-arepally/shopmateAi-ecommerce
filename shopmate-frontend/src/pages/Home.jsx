import { useEffect, useState } from "react";
import { Search, SlidersHorizontal, ArrowRight, Sparkles } from "lucide-react";
import { getProducts, getCategories } from "../api/products";
import ProductCard from "../components/ProductCard";
import Loading from "../components/Loading";

export default function Home() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [category, setCategory] = useState("");
  const [sortBy, setSortBy] = useState("newest");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const load = async (overrides = {}) => {
    setLoading(true); setError("");
    try {
      const data = await getProducts({ keyword, category, sortBy, page: 0, size: 20, ...overrides });
      setProducts(Array.isArray(data) ? data : data.content || data.products || []);
    } catch { setError("Could not load products. Make sure the Spring Boot backend is running and the API contract matches."); }
    finally { setLoading(false); }
  };
  useEffect(() => {
    getCategories().then((d) => setCategories(Array.isArray(d) ? d : d.content || d.categories || [])).catch(() => {});
    load();
  }, []);
  const submit = (e) => { e.preventDefault(); load(); };
  return <div>
    <section className="hero">
      <div className="hero-copy"><span className="eyebrow"><Sparkles size={14}/> A smarter way to shop</span><h1>Good finds.<br/><em>Great choices.</em></h1><p>Discover products you'll love, compare your options, and shop with a little help from AI.</p><form className="hero-search" onSubmit={submit}><Search size={19}/><input value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="Search laptops, headphones, accessories..."/><button>Search</button></form><div className="hero-note">Powered by ShopMate AI <span>·</span> Built for better shopping</div></div>
      <div className="hero-art"><div className="hero-circle"><div className="hero-bag">🛍️</div><div className="float-card float-one">✨ Smart picks</div><div className="float-card float-two">♡ Made for you</div></div></div>
    </section>
    <section className="catalog-section">
      <div className="section-heading"><div><span className="eyebrow">THE COLLECTION</span><h2>Explore products</h2><p>Find the right product for the right price.</p></div><div className="catalog-controls"><label className="select-wrap"><SlidersHorizontal size={15}/><select value={category} onChange={(e) => { setCategory(e.target.value); load({ category: e.target.value }); }}><option value="">All categories</option>{categories.map((c) => <option key={c.id ?? c.name} value={c.name || c}>{c.name || c}</option>)}</select></label><select className="sort-select" value={sortBy} onChange={(e) => { setSortBy(e.target.value); load({ sortBy: e.target.value }); }}><option value="newest">Newest</option><option value="price_asc">Price: low to high</option><option value="price_desc">Price: high to low</option><option value="rating">Top rated</option></select></div></div>
      {loading ? <Loading/> : error ? <div className="error-state">{error}<button className="outline-btn" onClick={() => load()}>Retry</button></div> : products.length ? <div className="product-grid">{products.map((p) => <ProductCard key={p.id ?? p.productId} product={p}/>)}</div> : <div className="empty-state"><h3>No products found</h3><p>Try a different search or category.</p><button className="outline-btn" onClick={() => { setKeyword(""); setCategory(""); load({ keyword: "", category: "" }); }}>Clear filters</button></div>}
    </section>
    <section className="ai-banner"><div className="ai-banner-icon"><Sparkles size={24}/></div><div><span className="eyebrow">MEET YOUR SHOPPING ASSISTANT</span><h2>Not sure what to buy?</h2><p>Describe what you need. ShopMate AI can search, compare and help you choose.</p></div><span className="ai-banner-hint">Tap the chat button <ArrowRight size={17}/></span></section>
  </div>;
}