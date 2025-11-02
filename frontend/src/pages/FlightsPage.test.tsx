import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { BrowserRouter } from "react-router-dom";
import FlightsPage from "./FlightsPage";
import * as AuthContextModule from "../context/AuthContext";
import axios from "axios";

// Mock axios
vi.mock("axios");
const mockedAxios = axios as any;

describe("FlightsPage", () => {
  const mockLogout = vi.fn();
  const mockUser = {
    empId: "EMP001",
    firstname: "John",
    email: "john.doe@airline.com",
    department: {
      deptId: 1,
      name: "Flight Operations",
    },
  };

  const sampleFlightResponse = {
    flights: [
      {
        flightId: 1,
        flightNumber: "CB1104",
        flightDate: "2025-06-15",
        departureTime: "08:00:00",
        arrivalTime: "11:30:00",
        departureAirport: {
          airportId: "JFK",
          name: "John F. Kennedy International Airport",
          city: "New York",
        },
        arrivalAirport: {
          airportId: "LAX",
          name: "Los Angeles International Airport",
          city: "Los Angeles",
        },
        availableSeats: 150,
        airplane: {
          airplaneId: "B737-800",
          type: "Boeing 737-800",
          totalSeats: 189,
        },
      },
      {
        flightId: 2,
        flightNumber: "CB1105",
        flightDate: "2025-06-15",
        departureTime: "14:00:00",
        arrivalTime: "17:30:00",
        departureAirport: {
          airportId: "JFK",
          name: "John F. Kennedy International Airport",
          city: "New York",
        },
        arrivalAirport: {
          airportId: "LAX",
          name: "Los Angeles International Airport",
          city: "Los Angeles",
        },
        availableSeats: 120,
        airplane: {
          airplaneId: "B737-800",
          type: "Boeing 737-800",
          totalSeats: 189,
        },
      },
    ],
    page: 0,
    limit: 10,
    totalResults: 2,
  };

  beforeEach(() => {
    vi.clearAllMocks();

    // Mock the useAuth hook
    vi.spyOn(AuthContextModule, "useAuth").mockReturnValue({
      user: mockUser,
      token: "mock-token",
      login: vi.fn(),
      logout: mockLogout,
      isAuthenticated: true,
      isLoading: false,
    });
  });

  const renderFlightsPage = () => {
    return render(
      <BrowserRouter>
        <FlightsPage />
      </BrowserRouter>
    );
  };

  it("should render the flights page with user information", () => {
    renderFlightsPage();

    expect(screen.getByText("Flight Search")).toBeInTheDocument();
    expect(screen.getByText(/Welcome,/i)).toBeInTheDocument();
    expect(screen.getAllByText(/John/i).length).toBeGreaterThan(0); // Name appears in strong tag and text
    expect(screen.getByText(/john.doe@airline.com/i)).toBeInTheDocument();
  });

  it("should render search form with all input fields", () => {
    renderFlightsPage();

    expect(screen.getByLabelText(/Flight Number/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Flight Date/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Departure Airport/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Arrival Airport/i)).toBeInTheDocument();
    expect(
      screen.getByRole("button", { name: /Search Flights/i })
    ).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /Clear/i })).toBeInTheDocument();
  });

  it("should fetch and display flights on search", async () => {
    mockedAxios.get.mockResolvedValue({ data: sampleFlightResponse });

    renderFlightsPage();

    const departureInput = screen.getByLabelText(/Departure Airport/i);
    const arrivalInput = screen.getByLabelText(/Arrival Airport/i);
    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });

    fireEvent.change(departureInput, { target: { value: "JFK" } });
    fireEvent.change(arrivalInput, { target: { value: "LAX" } });
    fireEvent.click(searchButton);

    // Wait for flights to be displayed
    await waitFor(() => {
      expect(mockedAxios.get).toHaveBeenCalledWith("/api/flights/search", {
        params: expect.objectContaining({
          departureAirport: "JFK",
          arrivalAirport: "LAX",
          page: 0,
          limit: 10,
        }),
      });
    });

    // Check that flight details are displayed
    expect(await screen.findByText("CB1104")).toBeInTheDocument();
    expect(screen.getByText("CB1105")).toBeInTheDocument();
    expect(screen.getAllByText("New York").length).toBeGreaterThan(0);
    expect(screen.getAllByText("Los Angeles").length).toBeGreaterThan(0);
  });

  it("should display a no results message when search returns empty", async () => {
    const emptyResponse = {
      flights: [],
      page: 0,
      limit: 10,
      totalResults: 0,
    };

    mockedAxios.get.mockResolvedValue({ data: emptyResponse });

    renderFlightsPage();

    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });
    fireEvent.click(searchButton);

    // Wait for no results message
    const noResultsMessage = await screen.findByText(/No flights found/i);
    expect(noResultsMessage).toBeInTheDocument();
    expect(
      screen.getByText(/Try adjusting your search criteria/i)
    ).toBeInTheDocument();
  });

  it("should display an error message on API failure", async () => {
    const error = {
      response: { status: 500 },
    };
    mockedAxios.get.mockRejectedValue(error);
    mockedAxios.isAxiosError = vi.fn().mockReturnValue(true);

    renderFlightsPage();

    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });
    fireEvent.click(searchButton);

    // Wait for error message
    const errorMessage = await screen.findByText(
      /Failed to search flights. Please try again./i
    );
    expect(errorMessage).toBeInTheDocument();
  });

  it("should handle 401 error and call logout", async () => {
    const error = {
      response: { status: 401 },
    };
    mockedAxios.get.mockRejectedValue(error);
    mockedAxios.isAxiosError = vi.fn().mockReturnValue(true);

    renderFlightsPage();

    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });
    fireEvent.click(searchButton);

    // Wait for session expired message and logout call
    await waitFor(() => {
      expect(
        screen.getByText(/Session expired. Please login again./i)
      ).toBeInTheDocument();
    });

    expect(mockLogout).toHaveBeenCalled();
  });

  it("should clear form fields when Clear button is clicked", async () => {
    renderFlightsPage();

    const flightNumberInput = screen.getByLabelText(
      /Flight Number/i
    ) as HTMLInputElement;
    const departureInput = screen.getByLabelText(
      /Departure Airport/i
    ) as HTMLInputElement;
    const arrivalInput = screen.getByLabelText(
      /Arrival Airport/i
    ) as HTMLInputElement;
    const clearButton = screen.getByRole("button", { name: /Clear/i });

    // Fill in form
    fireEvent.change(flightNumberInput, { target: { value: "CB1104" } });
    fireEvent.change(departureInput, { target: { value: "JFK" } });
    fireEvent.change(arrivalInput, { target: { value: "LAX" } });

    expect(flightNumberInput.value).toBe("CB1104");
    expect(departureInput.value).toBe("JFK");
    expect(arrivalInput.value).toBe("LAX");

    // Click clear
    fireEvent.click(clearButton);

    // Check fields are cleared
    expect(flightNumberInput.value).toBe("");
    expect(departureInput.value).toBe("");
    expect(arrivalInput.value).toBe("");
  });

  it("should search with all parameters", async () => {
    mockedAxios.get.mockResolvedValue({ data: sampleFlightResponse });

    renderFlightsPage();

    const flightNumberInput = screen.getByLabelText(/Flight Number/i);
    const dateInput = screen.getByLabelText(/Flight Date/i);
    const departureInput = screen.getByLabelText(/Departure Airport/i);
    const arrivalInput = screen.getByLabelText(/Arrival Airport/i);
    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });

    fireEvent.change(flightNumberInput, { target: { value: "CB1104" } });
    fireEvent.change(dateInput, { target: { value: "2025-06-15" } });
    fireEvent.change(departureInput, { target: { value: "JFK" } });
    fireEvent.change(arrivalInput, { target: { value: "LAX" } });
    fireEvent.click(searchButton);

    await waitFor(() => {
      expect(mockedAxios.get).toHaveBeenCalledWith("/api/flights/search", {
        params: {
          flightNumber: "CB1104",
          date: "2025-06-15",
          departureAirport: "JFK",
          arrivalAirport: "LAX",
          page: 0,
          limit: 10,
        },
      });
    });
  });

  it("should display loading state during search", async () => {
    // Mock a slow response
    mockedAxios.get.mockImplementation(
      () =>
        new Promise((resolve) =>
          setTimeout(() => resolve({ data: sampleFlightResponse }), 100)
        )
    );

    renderFlightsPage();

    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });
    fireEvent.click(searchButton);

    // Check for loading state
    await waitFor(() => {
      expect(screen.getByText(/Searching.../i)).toBeInTheDocument();
    });
  });

  it("should handle pagination correctly", async () => {
    const firstPageResponse = {
      ...sampleFlightResponse,
      page: 0,
      totalResults: 20,
    };

    const secondPageResponse = {
      flights: [
        {
          ...sampleFlightResponse.flights[0],
          flightId: 3,
          flightNumber: "CB1106",
        },
      ],
      page: 1,
      limit: 10,
      totalResults: 20,
    };

    // First search returns page 0
    mockedAxios.get.mockResolvedValueOnce({ data: firstPageResponse });

    renderFlightsPage();

    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });
    fireEvent.click(searchButton);

    // Wait for first page results
    await screen.findByText("CB1104");

    // Check pagination info
    expect(screen.getByText(/Page 1 of 2/i)).toBeInTheDocument();

    // Mock second page
    mockedAxios.get.mockResolvedValueOnce({ data: secondPageResponse });

    // Click next page
    const nextButton = screen.getByRole("button", { name: /Next/i });
    fireEvent.click(nextButton);

    // Wait for second page results
    await screen.findByText("CB1106");
    expect(screen.getByText(/Page 2 of 2/i)).toBeInTheDocument();
  });

  it("should call logout when logout button is clicked", () => {
    renderFlightsPage();

    const logoutButton = screen.getByRole("button", { name: /Logout/i });
    fireEvent.click(logoutButton);

    expect(mockLogout).toHaveBeenCalled();
  });

  it("should display flight seat information correctly", async () => {
    mockedAxios.get.mockResolvedValue({ data: sampleFlightResponse });

    renderFlightsPage();

    const searchButton = screen.getByRole("button", {
      name: /Search Flights/i,
    });
    fireEvent.click(searchButton);

    // Wait for results and check seat information
    await screen.findByText("CB1104");

    expect(screen.getByText("150")).toBeInTheDocument(); // Available seats
    expect(screen.getAllByText("/ 189")[0]).toBeInTheDocument(); // Total seats (multiple flights have the same total)
  });
});
