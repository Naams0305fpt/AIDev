import React, { useState, FormEvent } from "react";
import { useAuth } from "../context/AuthContext";
import axios from "axios";
import styles from "./FlightsPage.module.css";

interface AirportDto {
  airportId: string;
  name: string;
  city: string;
}

interface AirplaneDto {
  airplaneId: string;
  type: string;
  totalSeats: number;
}

interface FlightDto {
  flightId: number;
  flightNumber: string;
  flightDate: string;
  departureTime: string;
  arrivalTime: string;
  departureAirport: AirportDto;
  arrivalAirport: AirportDto;
  availableSeats: number;
  airplane: AirplaneDto;
}

interface PaginatedFlightResponse {
  flights: FlightDto[];
  page: number;
  limit: number;
  totalResults: number;
}

const FlightsPage: React.FC = () => {
  const { user, logout } = useAuth();

  // Form state
  const [flightNumber, setFlightNumber] = useState("");
  const [date, setDate] = useState("");
  const [departureAirport, setDepartureAirport] = useState("");
  const [arrivalAirport, setArrivalAirport] = useState("");

  // Results state
  const [flights, setFlights] = useState<FlightDto[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [hasSearched, setHasSearched] = useState(false);

  // Pagination state
  const [currentPage, setCurrentPage] = useState(0);
  const [totalResults, setTotalResults] = useState(0);
  const limit = 10;

  const handleSearch = async (
    e: FormEvent<HTMLFormElement>,
    page: number = 0
  ): Promise<void> => {
    e.preventDefault();
    setIsLoading(true);
    setError(null);
    setHasSearched(true);
    setCurrentPage(page);

    try {
      const params: any = {
        page,
        limit,
      };

      // Only add parameters if they have values
      if (flightNumber.trim()) params.flightNumber = flightNumber.trim();
      if (date) params.date = date;
      if (departureAirport.trim())
        params.departureAirport = departureAirport.trim();
      if (arrivalAirport.trim()) params.arrivalAirport = arrivalAirport.trim();

      const response = await axios.get<PaginatedFlightResponse>(
        "/api/flights/search",
        { params }
      );

      setFlights(response.data.flights);
      setTotalResults(response.data.totalResults);
    } catch (err) {
      if (axios.isAxiosError(err)) {
        if (err.response?.status === 401) {
          setError("Session expired. Please login again.");
          logout();
        } else {
          setError("Failed to search flights. Please try again.");
        }
      } else {
        setError("An unexpected error occurred");
      }
      setFlights([]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleNextPage = (e: FormEvent<HTMLFormElement>) => {
    handleSearch(e, currentPage + 1);
  };

  const handlePreviousPage = (e: FormEvent<HTMLFormElement>) => {
    handleSearch(e, currentPage - 1);
  };

  const handleClear = () => {
    setFlightNumber("");
    setDate("");
    setDepartureAirport("");
    setArrivalAirport("");
    setFlights([]);
    setError(null);
    setHasSearched(false);
    setCurrentPage(0);
    setTotalResults(0);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
    });
  };

  const formatTime = (timeString: string) => {
    return timeString.substring(0, 5); // Extract HH:MM from HH:MM:SS
  };

  const totalPages = Math.ceil(totalResults / limit);

  return (
    <div className={styles.container}>
      {/* Header */}
      <div className={styles.header}>
        <div className={styles.headerContent}>
          <div>
            <h1 className={styles.title}>Flight Search</h1>
            <p className={styles.subtitle}>
              Welcome, <strong>{user?.firstname}</strong> ({user?.email})
            </p>
          </div>
          <button onClick={logout} className={styles.logoutButton}>
            <svg
              className={styles.logoutIcon}
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"
              />
            </svg>
            Logout
          </button>
        </div>
      </div>

      {/* Main Content */}
      <div className={styles.content}>
        {/* Search Form */}
        <div className={styles.searchCard}>
          <h2 className={styles.searchTitle}>Search Flights</h2>
          <form
            onSubmit={(e) => handleSearch(e, 0)}
            className={styles.searchForm}
          >
            <div className={styles.formGrid}>
              <div className={styles.formGroup}>
                <label htmlFor="flightNumber" className={styles.label}>
                  Flight Number
                </label>
                <input
                  type="text"
                  id="flightNumber"
                  value={flightNumber}
                  onChange={(e) => setFlightNumber(e.target.value)}
                  className={styles.input}
                  placeholder="e.g., AA123"
                />
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="date" className={styles.label}>
                  Flight Date
                </label>
                <input
                  type="date"
                  id="date"
                  value={date}
                  onChange={(e) => setDate(e.target.value)}
                  className={styles.input}
                />
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="departureAirport" className={styles.label}>
                  Departure Airport
                </label>
                <input
                  type="text"
                  id="departureAirport"
                  value={departureAirport}
                  onChange={(e) => setDepartureAirport(e.target.value)}
                  className={styles.input}
                  placeholder="e.g., JFK"
                  maxLength={3}
                />
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="arrivalAirport" className={styles.label}>
                  Arrival Airport
                </label>
                <input
                  type="text"
                  id="arrivalAirport"
                  value={arrivalAirport}
                  onChange={(e) => setArrivalAirport(e.target.value)}
                  className={styles.input}
                  placeholder="e.g., LAX"
                  maxLength={3}
                />
              </div>
            </div>

            <div className={styles.buttonGroup}>
              <button
                type="submit"
                className={styles.searchButton}
                disabled={isLoading}
              >
                {isLoading ? (
                  <>
                    <svg className={styles.spinner} viewBox="0 0 24 24">
                      <circle
                        className={styles.spinnerCircle}
                        cx="12"
                        cy="12"
                        r="10"
                        stroke="currentColor"
                        strokeWidth="4"
                      />
                    </svg>
                    Searching...
                  </>
                ) : (
                  <>
                    <svg
                      className={styles.searchIcon}
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
                      />
                    </svg>
                    Search Flights
                  </>
                )}
              </button>
              <button
                type="button"
                onClick={handleClear}
                className={styles.clearButton}
              >
                Clear
              </button>
            </div>
          </form>
        </div>

        {/* Results Section */}
        {hasSearched && (
          <div className={styles.resultsSection}>
            {error && (
              <div className={styles.errorAlert}>
                <svg
                  className={styles.errorIcon}
                  fill="currentColor"
                  viewBox="0 0 20 20"
                >
                  <path
                    fillRule="evenodd"
                    d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z"
                    clipRule="evenodd"
                  />
                </svg>
                <span>{error}</span>
              </div>
            )}

            {!error && !isLoading && flights.length === 0 && (
              <div className={styles.noResults}>
                <svg
                  className={styles.noResultsIcon}
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
                  />
                </svg>
                <h3 className={styles.noResultsTitle}>No flights found</h3>
                <p className={styles.noResultsText}>
                  Try adjusting your search criteria
                </p>
              </div>
            )}

            {!error && flights.length > 0 && (
              <>
                <div className={styles.resultsHeader}>
                  <h3 className={styles.resultsTitle}>
                    Search Results
                    <span className={styles.resultsCount}>
                      {totalResults} flight{totalResults !== 1 ? "s" : ""} found
                    </span>
                  </h3>
                </div>

                <div className={styles.tableContainer}>
                  <table className={styles.table}>
                    <thead>
                      <tr>
                        <th>Flight</th>
                        <th>Date</th>
                        <th>Departure</th>
                        <th>Arrival</th>
                        <th>Aircraft</th>
                        <th>Available Seats</th>
                      </tr>
                    </thead>
                    <tbody>
                      {flights.map((flight) => (
                        <tr key={flight.flightId}>
                          <td>
                            <div className={styles.flightNumber}>
                              {flight.flightNumber}
                            </div>
                          </td>
                          <td>{formatDate(flight.flightDate)}</td>
                          <td>
                            <div className={styles.airportInfo}>
                              <div className={styles.airportCode}>
                                {flight.departureAirport.airportId}
                              </div>
                              <div className={styles.airportDetails}>
                                {flight.departureAirport.city}
                              </div>
                              <div className={styles.time}>
                                {formatTime(flight.departureTime)}
                              </div>
                            </div>
                          </td>
                          <td>
                            <div className={styles.airportInfo}>
                              <div className={styles.airportCode}>
                                {flight.arrivalAirport.airportId}
                              </div>
                              <div className={styles.airportDetails}>
                                {flight.arrivalAirport.city}
                              </div>
                              <div className={styles.time}>
                                {formatTime(flight.arrivalTime)}
                              </div>
                            </div>
                          </td>
                          <td>
                            <div className={styles.aircraftInfo}>
                              <div>{flight.airplane.type}</div>
                              <div className={styles.aircraftId}>
                                {flight.airplane.airplaneId}
                              </div>
                            </div>
                          </td>
                          <td>
                            <div className={styles.seatsInfo}>
                              <span className={styles.seatsCount}>
                                {flight.availableSeats}
                              </span>
                              <span className={styles.seatsTotal}>
                                / {flight.airplane.totalSeats}
                              </span>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                {/* Pagination */}
                {totalPages > 1 && (
                  <div className={styles.pagination}>
                    <button
                      onClick={(e: any) => handlePreviousPage(e)}
                      disabled={currentPage === 0}
                      className={styles.paginationButton}
                    >
                      Previous
                    </button>
                    <span className={styles.paginationInfo}>
                      Page {currentPage + 1} of {totalPages}
                    </span>
                    <button
                      onClick={(e: any) => handleNextPage(e)}
                      disabled={currentPage >= totalPages - 1}
                      className={styles.paginationButton}
                    >
                      Next
                    </button>
                  </div>
                )}
              </>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default FlightsPage;
