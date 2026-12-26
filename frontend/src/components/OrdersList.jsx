function money(n) {
  return `$${Number(n).toFixed(2)}`;
}

export default function OrdersList({ orders, onRefresh, loading }) {
  return (
    <>
      <div className="orders-head">
        <h2 className="section-title">Orders</h2>
        <button className="btn ghost" onClick={onRefresh} disabled={loading}>
          {loading ? 'Refreshing...' : 'Refresh'}
        </button>
      </div>

      {orders.length === 0 ? (
        <div className="empty">No orders yet. Place one above to see it here.</div>
      ) : (
        <div className="orders-list">
          {[...orders].reverse().map((o) => (
            <div className="order-row" key={o.id}>
              <div className="meta">
                <span className="oid">Order #{o.id}</span>
                <span className="desc">
                  {o.quantity} &times; {o.productName} &middot; for {o.userName}
                </span>
                {o.transactionId && (
                  <span className="paid-tag">Paid &middot; {o.transactionId}</span>
                )}
              </div>
              <span className="total">{money(o.total)}</span>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
