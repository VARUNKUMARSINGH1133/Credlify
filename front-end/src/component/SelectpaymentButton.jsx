import React,{ useState, useEffect, useContext } from 'react';
import { AuthContext } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const SelectPaymentButton = () => {
  const [ledgers, setLedgers] = useState([]);
  const { token } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    fetch('/api/getallledger', {
      headers: { Authorization: `Bearer ${token}` }
    })
      .then(res => res.json())
      .then(setLedgers);
  }, [token]);

  return (
    <div>
      <h2>Select Ledger for Payment</h2>
      <ul>
        {ledgers.map(ledger => (
          <li key={ledger.id}>
            {ledger.name} 
            <button
              onClick={() => navigate(`/record-payment/${ledger.id}`)}
              className="btn btn-secondary"
            >
              Select
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
};
export default SelectPaymentButton;
