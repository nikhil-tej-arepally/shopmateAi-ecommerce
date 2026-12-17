
import { useEffect, useState } from "react";
import {
  LayoutDashboard, Package, Users, ShoppingBag,
  Plus, Pencil, Trash2, X, RefreshCw, Search, LogOut,
  ChartColumn
} from "lucide-react";

import { useAuth } from "../context/AuthContext";

import {
  getAdminProducts,
  addProduct,
  updateProduct,
  deleteProduct,
  getAdminDashboard,
  getAdminCustomers,
  getAdminOrders,
  updateAdminOrderStatus
} from "../api/admin";

const emptyProduct = {
  name: "",
  brand: "",
  description: "",
  price: "",
  discountPrice: "",
  stockQuantity: "",
  imageUrl: "",
  categoryId: ""
};

function getRows(data) {
  if (Array.isArray(data)) return data;
  return data?.content || data?.products || data?.customers || data?.orders || [];
}

function money(value) {
  return `₹${Number(value || 0).toLocaleString("en-IN")}`;
}

export default function AdminDashboard() {
  const { user, logout } = useAuth();

  const [section, setSection] = useState("dashboard");
  const [dashboard, setDashboard] = useState(null);
  const [products, setProducts] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [orders, setOrders] = useState([]);

  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyProduct);

  async function loadSection(target = section) {
    setLoading(true);
    setError("");

    try {
      if (target === "dashboard") {
        const data = await getAdminDashboard();
        setDashboard(data);
      } else if (target === "products") {
        setProducts(getRows(await getAdminProducts()));
      } else if (target === "customers") {
        setCustomers(getRows(await getAdminCustomers()));
      } else if (target === "orders") {
        setOrders(getRows(await getAdminOrders()));
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        `Could not load ${target}. Check that the corresponding backend API exists.`
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadSection("dashboard");
  }, []);

  function changeSection(target) {
    setSection(target);
    setSearch("");
    setShowForm(false);
    loadSection(target);
  }

  function openAddForm() {
    setEditingId(null);
    setForm(emptyProduct);
    setError("");
    setShowForm(true);
  }

  function openEditForm(product) {
    setEditingId(product.id);

    setForm({
      name: product.name || "",
      brand: product.brand || "",
      description: product.description || "",
      price: product.price ?? "",
      discountPrice: product.discountPrice ?? "",
      stockQuantity: product.stockQuantity ?? "",
      imageUrl: product.imageUrl || "",
      categoryId: product.categoryId ?? product.category?.id ?? ""
    });

    setError("");
    setShowForm(true);
  }

  function changeField(event) {
    setForm({
      ...form,
      [event.target.name]: event.target.value
    });
  }

  async function saveProduct(event) {
    event.preventDefault();

    setError("");
    setSuccess("");

    const payload = {
      ...form,
      price: Number(form.price),
      discountPrice:
        form.discountPrice === "" ? null : Number(form.discountPrice),
      stockQuantity: Number(form.stockQuantity),
      categoryId:
        form.categoryId === "" ? null : Number(form.categoryId)
    };

    try {
      if (editingId) {
        await updateProduct(editingId, payload);
        setSuccess("Product updated successfully.");
      } else {
        await addProduct(payload);
        setSuccess("Product added successfully.");
      }

      setShowForm(false);
      setForm(emptyProduct);
      setEditingId(null);

      await loadSection("products");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Could not save product. Check the product API and required fields."
      );
    }
  }

  async function removeProduct(id) {
    if (!window.confirm("Are you sure you want to delete this product?")) {
      return;
    }

    setError("");
    setSuccess("");

    try {
      await deleteProduct(id);
      setSuccess("Product deleted successfully.");
      await loadSection("products");
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete product.");
    }
  }

  async function changeOrderStatus(id, status) {
    setError("");
    setSuccess("");

    try {
      await updateAdminOrderStatus(id, status);
      setSuccess("Order status updated.");
      await loadSection("orders");
    } catch (err) {
      setError(err.response?.data?.message || "Could not update order status.");
    }
  }

  const filteredProducts = products.filter((p) =>
    `${p.name || ""} ${p.brand || ""}`
      .toLowerCase()
      .includes(search.toLowerCase())
  );

  const menu = [
    { id: "dashboard", label: "Dashboard", icon: LayoutDashboard },
    { id: "products", label: "Products", icon: Package },
    { id: "customers", label: "Customers", icon: Users },
    { id: "orders", label: "Orders", icon: ShoppingBag }
  ];

  return (
    <div className="admin-layout">
      <aside className="admin-sidebar">

        <div className="admin-brand">
          <span className="brand-mark">S</span>
          <span>
            ShopMate <small>ADMIN</small>
          </span>
        </div>

        <div className="admin-menu-label">MENU</div>

        <nav className="admin-menu">
          {menu.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              className={
                section === id
                  ? "admin-menu-item active"
                  : "admin-menu-item"
              }
              onClick={() => changeSection(id)}
            >
              <Icon size={18} />
              {label}
            </button>
          ))}
        </nav>

        <button
          className="admin-logout"
          onClick={() => {
            logout();
            window.location.href = "/login";
          }}
        >
          <LogOut size={18} /> Sign out
        </button>

      </aside>

      <main className="admin-main">

        <header className="admin-topbar">
          <div>
            <span className="admin-overline">SHOPMATE MANAGEMENT</span>
            <h1>{menu.find((m) => m.id === section)?.label}</h1>
          </div>

          <div className="admin-profile">
            <div className="admin-avatar">A</div>
            <div>
              <strong>{user?.name || "Administrator"}</strong>
              <small>Administrator</small>
            </div>
          </div>
        </header>

        {error && (
          <div className="admin-alert error">{error}</div>
        )}

        {success && (
          <div className="admin-alert success">{success}</div>
        )}

        <div className="admin-toolbar">
          <p>Manage your ShopMate store from one place.</p>

          <button
            className="admin-refresh"
            onClick={() => loadSection()}
          >
            <RefreshCw size={15} /> Refresh
          </button>
        </div>

        {loading ? (
          <div className="admin-loading">Loading...</div>
        ) : (
          <>

            {/* DASHBOARD */}

            {section === "dashboard" && (
              <section>

                <div className="admin-stats">

                  <StatCard
                    label="Customers"
                    value={dashboard?.customers}
                    icon={<Users />}
                  />

                  <StatCard
                    label="Active products"
                    value={dashboard?.activeProducts}
                    icon={<Package />}
                  />

                  <StatCard
                    label="Low stock products"
                    value={dashboard?.lowStockProducts}
                    icon={<ShoppingBag />}
                  />

                  <StatCard
                    label="Placed orders"
                    value={dashboard?.pendingOrders}
                    icon={<ChartColumn />}
                  />

                </div>

                <div className="admin-panel">
                  <h2>Store management</h2>

                  <p>
                    Manage your products, customers and customer orders
                    from the admin dashboard.
                  </p>

                  <button
                    className="admin-primary"
                    onClick={() => changeSection("products")}
                  >
                    <Package size={16} /> Manage products
                  </button>
                </div>

              </section>
            )}

            {/* PRODUCTS */}

            {section === "products" && (
              <section className="admin-panel">

                <div className="admin-panel-heading">
                  <div>
                    <h2>Product management</h2>
                    <p>Add and maintain products in your store.</p>
                  </div>

                  <button
                    className="admin-primary"
                    onClick={openAddForm}
                  >
                    <Plus size={17} /> Add product
                  </button>
                </div>

                <div className="admin-search">
                  <Search size={17} />

                  <input
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    placeholder="Search products..."
                  />
                </div>

                <div className="admin-table-wrap">
                  <table className="admin-table">

                    <thead>
                      <tr>
                        <th>Product</th>
                        <th>Price</th>
                        <th>Stock</th>
                        <th>Category</th>
                        <th>Actions</th>
                      </tr>
                    </thead>

                    <tbody>
                      {filteredProducts.map((p) => (
                        <tr key={p.id}>

                          <td>
                            <div className="admin-product-cell">
                              <img
                                src={p.imageUrl || "https://placehold.co/60"}
                                alt=""
                              />

                              <div>
                                <strong>{p.name}</strong>
                                <small>{p.brand || "—"}</small>
                              </div>
                            </div>
                          </td>

                          <td>{money(p.discountPrice ?? p.price)}</td>

                          <td>{p.stockQuantity ?? "—"}</td>

                          <td>
                            {p.category?.name ||
                              p.categoryName ||
                              p.category ||
                              "—"}
                          </td>

                          <td>
                            <div className="admin-actions">
                              <button
                                title="Edit"
                                onClick={() => openEditForm(p)}
                              >
                                <Pencil size={16} />
                              </button>

                              <button
                                title="Delete"
                                onClick={() => removeProduct(p.id)}
                              >
                                <Trash2 size={16} />
                              </button>
                            </div>
                          </td>

                        </tr>
                      ))}

                      {!filteredProducts.length && (
                        <tr>
                          <td colSpan="5" className="admin-empty">
                            No products found.
                          </td>
                        </tr>
                      )}
                    </tbody>

                  </table>
                </div>

              </section>
            )}

            {/* CUSTOMERS */}

            
{section === "customers" && (
  <section className="admin-panel">
    <h2>Customers</h2>
    <p>Registered ShopMate customers.</p>

    <div className="admin-table-wrap">
      <table className="admin-table">
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
          </tr>
        </thead>

        <tbody>
          {customers.map((c) => (
            <tr key={c.id}>
              <td>{c.name || "—"}</td>
              <td>{c.email || "—"}</td>
            </tr>
          ))}

          {!customers.length && (
            <tr>
              <td colSpan="2" className="admin-empty">
                No customers found.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  </section>
)}


            {/* ORDERS */}

            {section === "orders" && (
              <section className="admin-panel">

                <h2>Orders</h2>
                <p>Review customer orders and update their status.</p>

                <div className="admin-table-wrap">
                  <table className="admin-table">

                    <thead>
                      <tr>
                        <th>Order ID</th>
                        <th>Customer</th>
                        <th>Total</th>
                        <th>Status</th>
                        <th>Update status</th>
                      </tr>
                    </thead>

                    <tbody>
                      {orders.map((o) => (
                        <tr key={o.id}>

                          <td>#{o.id}</td>

                          <td>
                            {o.user?.email ||
                              o.customerEmail ||
                              o.email ||
                              "—"}
                          </td>

                          <td>{money(o.totalAmount ?? o.total)}</td>

                          <td>{o.status || "—"}</td>

                          <td>
                            <select
                              value={o.status || ""}
                              onChange={(e) =>
                                changeOrderStatus(o.id, e.target.value)
                              }
                            >
                              {[
                                "PLACED",
                                "CONFIRMED",
                                "PROCESSING",
                                "SHIPPED",
                                "DELIVERED",
                                "CANCELLED"
                              ].map((s) => (
                                <option key={s} value={s}>
                                  {s}
                                </option>
                              ))}
                            </select>
                          </td>

                        </tr>
                      ))}

                      {!orders.length && (
                        <tr>
                          <td colSpan="5" className="admin-empty">
                            No orders found.
                          </td>
                        </tr>
                      )}
                    </tbody>

                  </table>
                </div>

              </section>
            )}

          </>
        )}

      </main>

      {/* ADD / EDIT PRODUCT MODAL */}

      {showForm && (
        <div className="admin-modal-backdrop">

          <form className="admin-modal" onSubmit={saveProduct}>

            <div className="admin-modal-heading">
              <div>
                <span className="admin-overline">PRODUCT CATALOG</span>

                <h2>
                  {editingId ? "Edit product" : "Add new product"}
                </h2>
              </div>

              <button
                type="button"
                className="admin-icon-button"
                onClick={() => setShowForm(false)}
              >
                <X size={20} />
              </button>
            </div>

            <div className="admin-form-grid">

              <label>
                Product name *
                <input
                  name="name"
                  required
                  value={form.name}
                  onChange={changeField}
                />
              </label>

              <label>
                Brand
                <input
                  name="brand"
                  value={form.brand}
                  onChange={changeField}
                />
              </label>

              <label>
                Price (₹) *
                <input
                  name="price"
                  type="number"
                  min="0"
                  step="0.01"
                  required
                  value={form.price}
                  onChange={changeField}
                />
              </label>

              <label>
                Discount price (₹)
                <input
                  name="discountPrice"
                  type="number"
                  min="0"
                  step="0.01"
                  value={form.discountPrice}
                  onChange={changeField}
                />
              </label>

              <label>
                Stock quantity *
                <input
                  name="stockQuantity"
                  type="number"
                  min="0"
                  required
                  value={form.stockQuantity}
                  onChange={changeField}
                />
              </label>

              <label>
                Category ID
                <input
                  name="categoryId"
                  type="number"
                  min="1"
                  value={form.categoryId}
                  onChange={changeField}
                  placeholder="Enter existing category ID"
                />
              </label>

              <label className="admin-full-field">
                Image URL
                <input
                  name="imageUrl"
                  type="url"
                  value={form.imageUrl}
                  onChange={changeField}
                  placeholder="https://..."
                />
              </label>

              <label className="admin-full-field">
                Description
                <textarea
                  name="description"
                  rows="4"
                  value={form.description}
                  onChange={changeField}
                />
              </label>

            </div>

            <div className="admin-modal-actions">

              <button
                type="button"
                className="admin-secondary"
                onClick={() => setShowForm(false)}
              >
                Cancel
              </button>

              <button className="admin-primary" type="submit">
                {editingId ? "Save changes" : "Create product"}
              </button>

            </div>

          </form>

        </div>
      )}

    </div>
  );
}

function StatCard({ label, value, icon }) {
  return (
    <div className="admin-stat-card">

      <div className="admin-stat-icon">
        {icon}
      </div>

      <span>{label}</span>

      <strong>{value ?? "—"}</strong>

    </div>
  );
}
