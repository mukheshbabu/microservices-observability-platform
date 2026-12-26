import { useState } from 'react';

// The "buy row" reused inside every product card: a quantity input plus the
// Place-order button. Owns only its own quantity; the actual API call is done
// by the parent through onPlace(quantity).
export default function OrderPanel({ onPlace, disabled, busy }) {
  const [qty, setQty] = useState(1);

  return (
    <div className="buy-row">
      <input
        type="number"
        min="1"
        value={qty}
        disabled={disabled || busy}
        onChange={(e) => setQty(Math.max(1, Number(e.target.value) || 1))}
        aria-label="Quantity"
      />
      <button
        className="btn"
        disabled={disabled || busy}
        onClick={() => onPlace(qty)}
      >
        {busy ? 'Placing...' : 'Place order'}
      </button>
    </div>
  );
}
