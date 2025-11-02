import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { BrowserRouter } from "react-router-dom";
import LoginPage from "./LoginPage";
import * as AuthContextModule from "../context/AuthContext";

// Mock react-router-dom's useNavigate
const mockNavigate = vi.fn();
vi.mock("react-router-dom", async () => {
  const actual = await vi.importActual("react-router-dom");
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

describe("LoginPage", () => {
  const mockLogin = vi.fn();

  beforeEach(() => {
    // Clear all mocks before each test
    vi.clearAllMocks();

    // Mock the useAuth hook
    vi.spyOn(AuthContextModule, "useAuth").mockReturnValue({
      user: null,
      token: null,
      login: mockLogin,
      logout: vi.fn(),
      isAuthenticated: false,
      isLoading: false,
    });
  });

  const renderLoginPage = () => {
    return render(
      <BrowserRouter>
        <LoginPage />
      </BrowserRouter>
    );
  };

  it("should render the login form correctly", () => {
    renderLoginPage();

    expect(screen.getByText("Airline Management System")).toBeInTheDocument();
    expect(screen.getByText("Employee Login")).toBeInTheDocument();
    expect(screen.getByLabelText(/Employee ID/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Password/i)).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /Login/i })).toBeInTheDocument();
  });

  it("should log in and navigate to /flights on successful login", async () => {
    // Mock successful login
    mockLogin.mockResolvedValue(undefined);

    renderLoginPage();

    // Simulate user typing
    const empIdInput = screen.getByLabelText(/Employee ID/i);
    const passwordInput = screen.getByLabelText(/Password/i);
    const loginButton = screen.getByRole("button", { name: /Login/i });

    fireEvent.change(empIdInput, { target: { value: "EMP001" } });
    fireEvent.change(passwordInput, { target: { value: "password123" } });

    // Simulate clicking login button
    fireEvent.click(loginButton);

    // Wait for login to be called
    await waitFor(() => {
      expect(mockLogin).toHaveBeenCalledWith("EMP001", "password123");
    });

    // Check that navigate was called with /flights
    await waitFor(() => {
      expect(mockNavigate).toHaveBeenCalledWith("/flights");
    });
  });

  it("should display an error message on failed login", async () => {
    // Mock failed login
    mockLogin.mockRejectedValue(new Error("Invalid employee ID or password"));

    renderLoginPage();

    const empIdInput = screen.getByLabelText(/Employee ID/i);
    const passwordInput = screen.getByLabelText(/Password/i);
    const loginButton = screen.getByRole("button", { name: /Login/i });

    fireEvent.change(empIdInput, { target: { value: "INVALID" } });
    fireEvent.change(passwordInput, { target: { value: "wrong" } });
    fireEvent.click(loginButton);

    // Wait for error message to appear
    const errorMessage = await screen.findByText(
      /Invalid employee ID or password/i
    );
    expect(errorMessage).toBeInTheDocument();

    // Check that navigate was NOT called
    expect(mockNavigate).not.toHaveBeenCalled();
  });

  it("should display validation error when fields are empty", async () => {
    renderLoginPage();

    const loginButton = screen.getByRole("button", { name: /Login/i });

    // Click login without entering credentials
    fireEvent.click(loginButton);

    // Wait for validation error
    const validationError = await screen.findByText(
      /Please enter both Employee ID and Password/i
    );
    expect(validationError).toBeInTheDocument();

    // Check that login was NOT called
    expect(mockLogin).not.toHaveBeenCalled();
    expect(mockNavigate).not.toHaveBeenCalled();
  });

  it("should disable submit button while loading", async () => {
    // Mock a slow login
    mockLogin.mockImplementation(
      () => new Promise((resolve) => setTimeout(resolve, 100))
    );

    renderLoginPage();

    const empIdInput = screen.getByLabelText(/Employee ID/i);
    const passwordInput = screen.getByLabelText(/Password/i);
    const loginButton = screen.getByRole("button", { name: /Login/i });

    fireEvent.change(empIdInput, { target: { value: "EMP001" } });
    fireEvent.change(passwordInput, { target: { value: "password123" } });
    fireEvent.click(loginButton);

    // Button should be disabled during loading
    await waitFor(() => {
      expect(loginButton).toBeDisabled();
    });
  });

  it("should clear error message when user starts typing", async () => {
    // Mock failed login
    mockLogin.mockRejectedValue(new Error("Invalid credentials"));

    renderLoginPage();

    const empIdInput = screen.getByLabelText(/Employee ID/i);
    const passwordInput = screen.getByLabelText(/Password/i);
    const loginButton = screen.getByRole("button", { name: /Login/i });

    // Trigger error
    fireEvent.change(empIdInput, { target: { value: "INVALID" } });
    fireEvent.change(passwordInput, { target: { value: "wrong" } });
    fireEvent.click(loginButton);

    // Wait for error to appear
    await screen.findByText(/Invalid credentials/i);

    // Clear mocks and set up successful login
    vi.clearAllMocks();
    mockLogin.mockResolvedValue(undefined);

    // Type in new credentials
    fireEvent.change(empIdInput, { target: { value: "EMP001" } });
    fireEvent.click(loginButton);

    // Error should be cleared
    await waitFor(() => {
      expect(
        screen.queryByText(/Invalid credentials/i)
      ).not.toBeInTheDocument();
    });
  });
});
