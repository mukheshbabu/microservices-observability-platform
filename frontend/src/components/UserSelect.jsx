// Dropdown to choose "who I am" for placing an order.
export default function UserSelect({ users, value, onChange }) {
  return (
    <div className="user-select">
      <label htmlFor="user">Shopping as</label>
      <select
        id="user"
        value={value ?? ''}
        onChange={(e) => onChange(Number(e.target.value))}
      >
        {users.length === 0 && <option value="">No users</option>}
        {users.map((u) => (
          <option key={u.id} value={u.id}>
            {u.name} ({u.email})
          </option>
        ))}
      </select>
    </div>
  );
}
