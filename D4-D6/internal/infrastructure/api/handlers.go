package api

import (
	"net/http"
	"skyroute/internal/application"
	"skyroute/internal/domain"

	"github.com/labstack/echo/v4"
)

type Handler struct {
	svc *application.Service
}

func NewHandler(svc *application.Service) *Handler {
	return &Handler{svc: svc}
}

func (h *Handler) GetCities(ctx echo.Context) error {
	cities, err := h.svc.GetCities(ctx.Request().Context())
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}
	result := make([]City, len(cities))
	for i, c := range cities {
		name := c.CityName
		result[i] = City{CityName: &name}
	}
	return ctx.JSON(http.StatusOK, result)
}

func (h *Handler) GetAirports(ctx echo.Context) error {
	airports, err := h.svc.GetAirports(ctx.Request().Context())
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}
	return ctx.JSON(http.StatusOK, mapAirports(airports))
}

func (h *Handler) GetCitiesCityNameAirports(ctx echo.Context, cityName string) error {
	airports, err := h.svc.GetAirportsByCity(ctx.Request().Context(), cityName)
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}
	if len(airports) == 0 {
		return ctx.JSON(http.StatusNotFound, Error{Message: strPtr("city not found")})
	}
	return ctx.JSON(http.StatusOK, mapAirports(airports))
}

func (h *Handler) GetAirportsAirportCodeScheduleInbound(ctx echo.Context, airportCode string) error {
	flights, err := h.svc.GetInboundSchedule(ctx.Request().Context(), airportCode)
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}
	if len(flights) == 0 {
		return ctx.JSON(http.StatusNotFound, Error{Message: strPtr("airport not found")})
	}
	result := make([]InboundFlight, len(flights))
	for i, f := range flights {
		f := f
		days := make([]int, len(f.DaysOfWeek))
		for j, d := range f.DaysOfWeek {
			days[j] = int(d)
		}
		result[i] = InboundFlight{
			FlightNo:    &f.FlightNo,
			Origin:      &f.Origin,
			ArrivalTime: &f.ArrivalTime,
			DaysOfWeek:  &days,
		}
	}
	return ctx.JSON(http.StatusOK, result)
}

func (h *Handler) GetAirportsAirportCodeScheduleOutbound(ctx echo.Context, airportCode string) error {
	flights, err := h.svc.GetOutboundSchedule(ctx.Request().Context(), airportCode)
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}
	if len(flights) == 0 {
		return ctx.JSON(http.StatusNotFound, Error{Message: strPtr("airport not found")})
	}
	result := make([]OutboundFlight, len(flights))
	for i, f := range flights {
		f := f
		days := make([]int, len(f.DaysOfWeek))
		for j, d := range f.DaysOfWeek {
			days[j] = int(d)
		}
		result[i] = OutboundFlight{
			FlightNo:      &f.FlightNo,
			Destination:   &f.Destination,
			DepartureTime: &f.DepartureTime,
			DaysOfWeek:    &days,
		}
	}
	return ctx.JSON(http.StatusOK, result)
}

func (h *Handler) GetFlightsSearch(ctx echo.Context, params GetFlightsSearchParams) error {
	maxCons := -1
	if params.MaxConnections != nil {
		maxCons = int(*params.MaxConnections)
	}

	results, err := h.svc.SearchFlights(
		ctx.Request().Context(),
		params.From,
		params.To,
		params.DepartureDate.Time,
		string(params.BookingClass),
		maxCons,
	)
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}

	out := make([]FlightSearchResult, len(results))
	for i, r := range results {
		r := r
		price := float32(r.Price)
		out[i] = FlightSearchResult{
			RouteNo:     &r.RouteNo,
			Departure:   &r.Departure,
			Arrival:     &r.Arrival,
			Connections: &r.Connections,
			Price:       &price,
		}
	}
	return ctx.JSON(http.StatusOK, out)
}

func (h *Handler) PostBookings(ctx echo.Context) error {
	var req BookingRequest
	if err := ctx.Bind(&req); err != nil {
		return ctx.JSON(http.StatusBadRequest, Error{Message: strPtr("invalid body")})
	}

	result, err := h.svc.CreateBooking(ctx.Request().Context(), domain.BookingRequest{
		FlightID:      req.FlightId,
		PassengerName: req.PassengerName,
		PassengerID:   req.PassengerId,
		BookingClass:  string(req.BookingClass),
	})
	if err != nil {
		return ctx.JSON(http.StatusInternalServerError, Error{Message: strPtr(err.Error())})
	}
	return ctx.JSON(http.StatusCreated, map[string]string{"book_ref": result.BookRef})
}

func (h *Handler) PostCheckIn(ctx echo.Context) error {
	var req CheckInRequest
	if err := ctx.Bind(&req); err != nil {
		return ctx.JSON(http.StatusBadRequest, Error{Message: strPtr("invalid body")})
	}

	bp, err := h.svc.CheckIn(ctx.Request().Context(), req.TicketNo, req.FlightId, req.SeatNo)
	if err != nil {
		return ctx.JSON(http.StatusNotFound, Error{Message: strPtr(err.Error())})
	}
	return ctx.JSON(http.StatusOK, BoardingPass{
		TicketNo:     &bp.TicketNo,
		FlightId:     &bp.FlightID,
		BoardingNo:   &bp.BoardingNo,
		SeatNo:       &bp.SeatNo,
		BoardingTime: &bp.BoardingTime,
	})
}

func strPtr(s string) *string { return &s }

func mapAirports(airports []domain.Airport) []Airport {
	result := make([]Airport, len(airports))
	for i, a := range airports {
		a := a
		result[i] = Airport{
			AirportCode: &a.AirportCode,
			AirportName: &a.AirportName,
			City:        &a.City,
		}
	}
	return result
}
