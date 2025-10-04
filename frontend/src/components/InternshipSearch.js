import React, { useState, useEffect } from 'react';
import { internshipAPI } from '../services/api';

const InternshipSearch = () => {
  const [internships, setInternships] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [filters, setFilters] = useState({
    isRemote: '',
    isPaid: '',
    tags: ''
  });
  const [pagination, setPagination] = useState({
    page: 0,
    size: 10,
    totalPages: 0,
    totalElements: 0
  });

  useEffect(() => {
    fetchInternships();
  }, [pagination.page]); // eslint-disable-line react-hooks/exhaustive-deps

  const fetchInternships = async () => {
    setLoading(true);
    try {
      let response;
      if (searchTerm) {
        response = await internshipAPI.search(searchTerm, pagination.page, pagination.size);
      } else if (filters.isRemote || filters.isPaid || filters.tags) {
        const filterParams = {
          page: pagination.page,
          size: pagination.size
        };
        
        if (filters.isRemote) {
          filterParams.isRemote = filters.isRemote === 'true';
        }
        
        if (filters.isPaid) {
          filterParams.isPaid = filters.isPaid === 'true';
        }
        
        if (filters.tags) {
          filterParams.tags = filters.tags;
        }
        
        response = await internshipAPI.filter(filterParams);
      } else {
        response = await internshipAPI.getActive(pagination.page, pagination.size);
      }
      
      setInternships(response.data.content || []);
      setPagination(prev => ({
        ...prev,
        totalPages: response.data.totalPages || 0,
        totalElements: response.data.totalElements || 0
      }));
    } catch (error) {
      console.error('Error fetching internships:', error);
      setInternships([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    setPagination(prev => ({ ...prev, page: 0 }));
    fetchInternships();
  };

  const handleFilterChange = (e) => {
    setFilters({
      ...filters,
      [e.target.name]: e.target.value
    });
  };

  const applyFilters = () => {
    setPagination(prev => ({ ...prev, page: 0 }));
    fetchInternships();
  };

  const clearFilters = () => {
    setSearchTerm('');
    setFilters({ isRemote: '', isPaid: '', tags: '' });
    setPagination(prev => ({ ...prev, page: 0 }));
    setTimeout(fetchInternships, 100);
  };

  const handlePageChange = (newPage) => {
    setPagination(prev => ({ ...prev, page: newPage }));
  };

  return (
    <div>
      <div className="card">
        <h2>Search Internships</h2>
        <p>Find internships aggregated from LinkedIn, Indeed, Cuvette, Unstop, and more</p>
        
        <form onSubmit={handleSearch} className="search-bar">
          <input
            type="text"
            placeholder="Search by title, company, or skills..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
          <button type="submit" className="btn">Search</button>
        </form>
        
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem', marginTop: '1rem' }}>
          <select name="isRemote" value={filters.isRemote} onChange={handleFilterChange}>
            <option value="">All Locations</option>
            <option value="true">Remote Only</option>
            <option value="false">On-site Only</option>
          </select>
          
          <select name="isPaid" value={filters.isPaid} onChange={handleFilterChange}>
            <option value="">All Types</option>
            <option value="true">Paid Only</option>
            <option value="false">Unpaid Only</option>
          </select>
          
          <input
            type="text"
            name="tags"
            placeholder="Tags (e.g., #Remote, #Java)"
            value={filters.tags}
            onChange={handleFilterChange}
          />
          
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button type="button" onClick={applyFilters} className="btn">Apply Filters</button>
            <button type="button" onClick={clearFilters} className="btn btn-secondary">Clear</button>
          </div>
        </div>
      </div>

      {loading ? (
        <div className="loading">Searching internships...</div>
      ) : (
        <>
          <div style={{ marginBottom: '1rem' }}>
            <p>Found {pagination.totalElements} internships</p>
          </div>
          
          {internships.length > 0 ? (
            <div>
              {internships.map((internship) => (
                <div key={internship.id} className="card internship-card">
                  <h3 className="internship-title">{internship.title}</h3>
                  <p className="internship-company">{internship.company}</p>
                  
                  <div className="internship-details">
                    {internship.location && <span className="internship-tag">{internship.location}</span>}
                    {internship.isRemote && <span className="internship-tag internship-remote">Remote</span>}
                    {internship.isPaid && <span className="internship-tag internship-paid">Paid</span>}
                    {internship.stipend && <span className="internship-tag">₹{internship.stipend}/month</span>}
                    {internship.sourcePlatform && <span className="internship-tag">Source: {internship.sourcePlatform}</span>}
                  </div>
                  
                  <p style={{ margin: '1rem 0', color: '#666' }}>
                    {internship.description?.substring(0, 200)}...
                  </p>
                  
                  {internship.tags && (
                    <div style={{ marginBottom: '1rem' }}>
                      {internship.tags.split(',').map((tag, index) => (
                        <span key={index} className="internship-tag" style={{ marginRight: '0.5rem' }}>
                          {tag.trim()}
                        </span>
                      ))}
                    </div>
                  )}
                  
                  <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
                    {internship.externalUrl ? (
                      <a href={internship.externalUrl} target="_blank" rel="noopener noreferrer" className="btn">
                        Apply on {internship.sourcePlatform || 'Original Site'}
                      </a>
                    ) : (
                      <span className="btn" style={{ opacity: 0.6, cursor: 'not-allowed' }}>
                        Application Link Coming Soon
                      </span>
                    )}
                    
                    <button className="btn btn-secondary">Track Application</button>
                  </div>
                  
                  {internship.applicationDeadline && (
                    <p style={{ marginTop: '0.5rem', fontSize: '0.9rem', color: '#dc3545' }}>
                      Deadline: {new Date(internship.applicationDeadline).toLocaleDateString()}
                    </p>
                  )}
                </div>
              ))}
              
              {/* Pagination */}
              {pagination.totalPages > 1 && (
                <div style={{ display: 'flex', justifyContent: 'center', gap: '0.5rem', marginTop: '2rem' }}>
                  <button 
                    onClick={() => handlePageChange(pagination.page - 1)}
                    disabled={pagination.page === 0}
                    className="btn btn-secondary"
                  >
                    Previous
                  </button>
                  
                  <span style={{ padding: '0.75rem 1rem', background: '#f8f9fa', borderRadius: '5px' }}>
                    Page {pagination.page + 1} of {pagination.totalPages}
                  </span>
                  
                  <button 
                    onClick={() => handlePageChange(pagination.page + 1)}
                    disabled={pagination.page >= pagination.totalPages - 1}
                    className="btn btn-secondary"
                  >
                    Next
                  </button>
                </div>
              )}
            </div>
          ) : (
            <div className="empty-state">
              <h3>No internships found</h3>
              <p>Try adjusting your search terms or filters. Our system is continuously aggregating new opportunities.</p>
              <button onClick={clearFilters} className="btn">Clear Filters</button>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default InternshipSearch;