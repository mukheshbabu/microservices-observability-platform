import OrderPanel from './OrderPanel.jsx';

// A little emoji per product just for visual flavour (falls back to a box).
const ICONS = {
  Laptop: '💻',
  'Wireless Mouse': '🖱️',
  'Mechanical Keyboard': '⌨️',
  Monitor: '🖥️',
};

function money(n) {
  return `$${Number(n).toFixed(2)}`;
}

export default function ProductGrid({ products, onOrder, orderingId, canOrder }) {
  if (products.length === 0) {
    return <div className="empty">No products in the catalog.</div>;
  }

  return (
    <div className="product-grid">
      {products.map((p) => (
        <div className="product-card" key={p.id}>
          <div className="thumb">{ICONS[p.name] || '📦'}</div>
          <div className="name">{p.name}</div>
          <div className="price">{money(p.price)}</div>
          <OrderPanel
            disabled={!canOrder}
            busy={orderingId === p.id}
            onPlace={(qty) => onOrder(p, qty)}
          />
        </div>
      ))}
    </div>
  );
}
