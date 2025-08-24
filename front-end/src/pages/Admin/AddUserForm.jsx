import React, { useState } from 'react';

const AddUserForm = ({ onSubmit, onCancel, loading, error }) => {
  const [form, setForm] = useState({
    username: '',
    password: '',
    email: '',
    phone: '',
    role: 'OWNER',
  });

  const handleChange = e => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = e => {
    e.preventDefault();
    onSubmit(form);
  };

  return (
    
    <form onSubmit={handleSubmit} className="space-y-4 bg-gray-50 p-4 rounded shadow">
      <input
        type="text"
        name="username"
        placeholder="Username"
        value={form.username}
        onChange={handleChange}
        required
        className="w-full px-3 py-2 border rounded"
      />
      <input
        type="password"
        name="password"
        placeholder="Password"
        value={form.password}
        onChange={handleChange}
        required
        className="w-full px-3 py-2 border rounded"
      />
      <input
        type="email"
        name="email"
        placeholder="Email"
        value={form.email}
        onChange={handleChange}
        required
        className="w-full px-3 py-2 border rounded"
      />
      <input
        type="text"
        name="phone"
        placeholder="Phone"
        value={form.phone}
        onChange={handleChange}
        required
        className="w-full px-3 py-2 border rounded"
        pattern="\d{7,15}"
        title="Phone number must be 7 to 15 digits"
      />
      <select
        name="role"
        value={form.role}
        onChange={handleChange}
        required
        className="w-full px-3 py-2 border rounded"
      >
        <option value="OWNER">Owner</option>
        <option value="ADMIN">Admin</option>
      </select>
      {error && <div className="text-red-600">{error}</div>}
      <div className="flex space-x-2">
        <button
          type="submit"
          className="py-2 px-4 bg-blue-600 text-white rounded hover:bg-blue-700 transition"
          disabled={loading}
        >
          {loading ? 'Adding...' : 'Add User'}
        </button>
        <button
          type="button"
          className="py-2 px-4 bg-gray-400 text-white rounded hover:bg-gray-500 transition"
          onClick={onCancel}
        >
          Cancel
        </button>
      </div>
    </form>
  );
};

export default AddUserForm;
