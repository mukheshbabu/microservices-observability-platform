import { useEffect, useState, useCallback } from 'react';
import { api, ApiError } from './api.js';
import StatusBanner from './components/StatusBanner.jsx';
import UserSelect from './components/UserSelect.jsx';
import ProductGrid from './components/ProductGrid.jsx';
import OrdersList from './components/OrdersList.jsx';

export default function App() {
  const [products, setProducts] = useState([]);
  const [users, setUsers] = useState([]);
  const [orders, setOrders] = useState([]);
  const [currentUserId, setCurrentUserId] = useState(null);

  const [loading, setLoading] = useState(true);
  const [ordersLoading, setOrdersLoading] = useState(false);
  const [orderingId, setOrderingId] = useState(null);
  const [status, setStatus] = useState(null);

  // ---- initial load: products + users + orders in parallel ----
  useEffect(() => {
    let cancelled = false;
    (async () => {
      setLoading(true);
      try {
        const [prods, usrs, ords] = await Promise.all([
          api.getProducts(),
          api.getUsers(),
          api.getOrders(),
        ]);
        if (cancelled) return;
        setProducts(prods || []);
        setUsers(usrs || []);
        setOrders(ords || []);
        if (usrs && usrs.length > 0) setCurrentUserId(usrs[0].id);
      } catch (err) {
        if (!cancelled) {
          setStatus({ type: 'error', text: describe(err) });
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  const refreshOrders = useCallback(async () => {
    setOrdersLoading(true);
    try {
      const ords = await api.getOrders();
      setOrders(ords || []);
    } catch (err) {
      setStatus({ type: 'error', text: describe(err) });
    } finally {
      setOrdersLoading(false);
    }
  }, []);

  const placeOrder = useCallback(
    async (product, quantity) => {
      if (!currentUserId) {
        setStatus({ type: 'info', text: 'Pick a user first.' });
        return;
      }
      setOrderingId(product.id);
      setStatus(null);
      try {
        const order = await api.createOrder(currentUserId, product.id, quantity);
        const txn = order.transactionId ? ` Payment approved (${order.transactionId}).` : '';
        setStatus({
          type: 'success',
          text: `Order #${order.id} confirmed: ${order.quantity} x ${order.productName} for $${Number(
            order.total
          ).toFixed(2)}.${txn} A confirmation was sent to ${order.userName}.`,
        });
        // show it immediately, then reconcile with the server
        setOrders((prev) => [...prev, order]);
        refreshOrders();
      } catch (err) {
        setStatus({ type: 'error', text: describe(err) });
      } finally {
        setOrderingId(null);
      }
    },
    [currentUserId, refreshOrders]
  );

  return (
    <div className="app">
      <header className="app-header">
        <div className="brand">
          <div className="logo">🛍️</div>
          <div>
            <h1>Micro Shop</h1>
            <p>A demo storefront on the microservices platform</p>
          </div>
        </div>
        <UserSelect users={users} value={currentUserId} onChange={setCurrentUserId} />
      </header>

      <StatusBanner status={status} onClose={() => setStatus(null)} />

      <h2 className="section-title">Products</h2>
      {loading ? (
        <div className="loading">Loading catalog...</div>
      ) : (
        <ProductGrid
          products={products}
          onOrder={placeOrder}
          orderingId={orderingId}
          canOrder={Boolean(currentUserId)}
        />
      )}

      <OrdersList orders={orders} onRefresh={refreshOrders} loading={ordersLoading} />
    </div>
  );
}

function describe(err) {
  if (err instanceof ApiError) return err.message;
  return 'Something went wrong. Please try again.';
}
