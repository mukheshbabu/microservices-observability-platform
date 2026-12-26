// A dismissable message bar shown at the top of the page.
// `status` is { type: 'success' | 'error' | 'info', text: string } or null.
export default function StatusBanner({ status, onClose }) {
  if (!status) return null;
  return (
    <div className={`banner ${status.type}`}>
      <span>{status.text}</span>
      <button aria-label="Dismiss" onClick={onClose}>
        &times;
      </button>
    </div>
  );
}
