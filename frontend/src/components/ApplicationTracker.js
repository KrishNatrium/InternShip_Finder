import React, { useState, useEffect } from 'react';
import { applicationAPI } from '../services/api';

const ApplicationTracker = ({ user }) => {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAddForm, setShowAddForm] = useState(false);
  const [newApplication, setNewApplication] = useState({
    internshipId: '',
    status: 'APPLIED',
    notes: '',
    externalUrl: ''
  });

  useEffect(() => {
    fetchApplications();
  }, []);

  const fetchApplications = async () => {
    try {
      const response = await applicationAPI.getMyApplications();
      setApplications(response.data.content || []);
    } catch (error) {
      console.error('Error fetching applications:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleStatusUpdate = async (applicationId, newStatus) => {
    try {
      await applicationAPI.updateStatus(applicationId, newStatus);
      fetchApplications(); // Refresh the list
    } catch (error) {
      console.error('Error updating status:', error);
    }
  };

  const handleNotesUpdate = async (applicationId, notes) => {
    try {
      await applicationAPI.updateNotes(applicationId, notes);
      fetchApplications(); // Refresh the list
    } catch (error) {
      console.error('Error updating notes:', error);
    }
  };

  const getStatusColor = (status) => {
    const colors = {
      APPLIED: '#007bff',
      INTERVIEW: '#ffc107',
      SELECTED: '#28a745',
      REJECTED: '#dc3545',
      COMPLETED: '#6f42c1'
    };
    return colors[status] || '#6c757d';
  };

  const getStatusText = (status) => {
    const texts = {
      APPLIED: 'Applied',
      INTERVIEW: 'Interview',
      SELECTED: 'Selected',
      REJECTED: 'Rejected',
      COMPLETED: 'Completed'
    };
    return texts[status] || status;
  };

  if (loading) {
    return <div className="loading">Loading your applications...</div>;
  }

  return (
    <div>
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h2>My Applications</h2>
            <p>Track your internship applications manually</p>
          </div>
          <button 
            onClick={() => setShowAddForm(!showAddForm)} 
            className="btn"
          >
            {showAddForm ? 'Cancel' : 'Track New Application'}
          </button>
        </div>

        {showAddForm && (
          <div style={{ marginTop: '2rem', padding: '1rem', background: '#f8f9fa', borderRadius: '5px' }}>
            <h4>Add New Application</h4>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginTop: '1rem' }}>
              <input
                type="text"
                placeholder="Company/Position Name"
                value={newApplication.internshipId}
                onChange={(e) => setNewApplication({...newApplication, internshipId: e.target.value})}
              />
              <select
                value={newApplication.status}
                onChange={(e) => setNewApplication({...newApplication, status: e.target.value})}
              >
                <option value="APPLIED">Applied</option>
                <option value="INTERVIEW">Interview</option>
                <option value="SELECTED">Selected</option>
                <option value="REJECTED">Rejected</option>
                <option value="COMPLETED">Completed</option>
              </select>
            </div>
            <input
              type="url"
              placeholder="External Application URL"
              value={newApplication.externalUrl}
              onChange={(e) => setNewApplication({...newApplication, externalUrl: e.target.value})}
              style={{ width: '100%', marginTop: '1rem' }}
            />
            <textarea
              placeholder="Notes about this application..."
              value={newApplication.notes}
              onChange={(e) => setNewApplication({...newApplication, notes: e.target.value})}
              rows="3"
              style={{ width: '100%', marginTop: '1rem' }}
            />
            <button 
              onClick={() => {
                // This would normally call the API to create a new application
                console.log('Adding application:', newApplication);
                setShowAddForm(false);
                setNewApplication({ internshipId: '', status: 'APPLIED', notes: '', externalUrl: '' });
              }}
              className="btn"
              style={{ marginTop: '1rem' }}
            >
              Add Application
            </button>
          </div>
        )}
      </div>

      {applications.length > 0 ? (
        <div>
          {applications.map((application) => (
            <div key={application.id} className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <div style={{ flex: 1 }}>
                  <h3>{application.internship?.title || 'Application'}</h3>
                  <p style={{ color: '#666', marginBottom: '1rem' }}>
                    {application.internship?.companyName || 'Company Name'}
                  </p>
                  
                  <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1rem' }}>
                    <span 
                      style={{ 
                        padding: '0.25rem 0.75rem', 
                        borderRadius: '15px', 
                        background: getStatusColor(application.status),
                        color: 'white',
                        fontSize: '0.875rem',
                        fontWeight: '500'
                      }}
                    >
                      {getStatusText(application.status)}
                    </span>
                    
                    <select
                      value={application.status}
                      onChange={(e) => handleStatusUpdate(application.id, e.target.value)}
                      style={{ padding: '0.25rem 0.5rem', fontSize: '0.875rem' }}
                    >
                      <option value="APPLIED">Applied</option>
                      <option value="INTERVIEW">Interview</option>
                      <option value="SELECTED">Selected</option>
                      <option value="REJECTED">Rejected</option>
                      <option value="COMPLETED">Completed</option>
                    </select>
                  </div>
                  
                  {application.notes && (
                    <div style={{ background: '#f8f9fa', padding: '1rem', borderRadius: '5px', marginBottom: '1rem' }}>
                      <strong>Notes:</strong>
                      <p style={{ marginTop: '0.5rem', marginBottom: 0 }}>{application.notes}</p>
                    </div>
                  )}
                  
                  <div style={{ display: 'flex', gap: '1rem', fontSize: '0.875rem', color: '#666' }}>
                    <span>Applied: {new Date(application.createdAt).toLocaleDateString()}</span>
                    {application.updatedAt !== application.createdAt && (
                      <span>Updated: {new Date(application.updatedAt).toLocaleDateString()}</span>
                    )}
                  </div>
                </div>
                
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                  {application.internship?.externalUrl && (
                    <a 
                      href={application.internship.externalUrl} 
                      target="_blank" 
                      rel="noopener noreferrer"
                      className="btn btn-secondary"
                      style={{ fontSize: '0.875rem' }}
                    >
                      View Original
                    </a>
                  )}
                  
                  <button 
                    onClick={() => {
                      const notes = prompt('Update notes:', application.notes || '');
                      if (notes !== null) {
                        handleNotesUpdate(application.id, notes);
                      }
                    }}
                    className="btn btn-secondary"
                    style={{ fontSize: '0.875rem' }}
                  >
                    Edit Notes
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="empty-state">
          <h3>No applications tracked yet</h3>
          <p>Start tracking your internship applications to keep everything organized.</p>
          <button onClick={() => setShowAddForm(true)} className="btn">
            Track Your First Application
          </button>
        </div>
      )}
    </div>
  );
};

export default ApplicationTracker;