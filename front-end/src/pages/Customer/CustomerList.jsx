import React, { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import UserNavbar from "../../component/UserNavbar";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

const CustomerList = () => {
  const { ownerId } = useParams();
  const [customers, setCustomers] = useState([]);
  const [error, setError] = useState('');
  const [reminderStatus, setReminderStatus] = useState('');
  const [reminderLoading, setReminderLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/allcustomer`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch customers');
        return res.json();
      })
      .then(setCustomers)
      .catch(err => setError(err.message));
  }, []);

  const handleCustomerClick = (customerId) => {
    navigate(`/customers/detail/${customerId}`);
  };

  const handleAddCustomer = () => {
    navigate(`/customers/add/${ownerId}`);
  };

  // Handler for sending SMS reminders
  const handleSendReminders = () => {
    setReminderLoading(true);
    setReminderStatus('');
    setError('');
    const token = localStorage.getItem('token');
    fetch(`${API_BASE_URL}/reminders/sms`, {
      method: 'POST',
      headers: { 'Authorization': `Bearer ${token}` }
    })
      .then(res => {
        if (!res.ok) throw new Error('Failed to send reminders');
        return res.text();
      })
      .then(msg => setReminderStatus(msg))
      .catch(err => setError(err.message))
      .finally(() => setReminderLoading(false));
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <UserNavbar />
      <div className="max-w-xl mx-auto mt-10 bg-white shadow-lg rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6 text-gray-800">My Customers</h2>
        <div className="flex gap-4 mb-4">
          <button
            onClick={handleAddCustomer}
            className="bg-green-600 hover:bg-green-700 text-white font-semibold py-2 px-4 rounded shadow"
          >
            Add Customer
          </button>
          <button
            onClick={handleSendReminders}
            className={`bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 px-4 rounded shadow ${reminderLoading ? 'opacity-50 cursor-not-allowed' : ''}`}
            disabled={reminderLoading}
          >
            {reminderLoading ? "Sending..." : "Send Payment Reminders"}
          </button>
        </div>
        {reminderStatus && <div className="text-green-600 mb-4">{reminderStatus}</div>}
        {error && <div className="text-red-600 mb-4">{error}</div>}
        <ul className="space-y-3">
          {customers.length > 0 ? (
            customers.map(customer => (
              <li
                key={customer.id}
                className="bg-gray-50 rounded px-3 py-2 shadow-sm cursor-pointer hover:bg-blue-50"
                onClick={() => handleCustomerClick(customer.id)}
              >
                <span className="font-semibold">{customer.name}</span>
                <span className="text-gray-500 ml-2">(ID: {customer.id})</span>
                <span className="text-gray-500 ml-2">{customer.email}</span>
              </li>
            ))
          ) : (
            <li className="text-gray-500">No customers found.</li>
          )}
        </ul>
      </div>
    </div>
  );
};

export default CustomerList;