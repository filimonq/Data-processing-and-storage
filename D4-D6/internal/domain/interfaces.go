package domain

import (
	"context"
	"time"
)

type FlightRepository interface {
	GetCities(ctx context.Context) ([]City, error)
	GetAirports(ctx context.Context) ([]Airport, error)
	GetAirportsByCity(ctx context.Context, cityName string) ([]Airport, error)

	GetInboundSchedule(ctx context.Context, airportCode string) ([]InboundFlight, error)
	GetOutboundSchedule(ctx context.Context, airportCode string) ([]OutboundFlight, error)

	SearchFlights(ctx context.Context, from, to string, date time.Time, class string, maxCons int) ([]FlightSearchResult, error)

	CreateBooking(ctx context.Context, req BookingRequest) (BookingResult, error)
	CheckIn(ctx context.Context, ticketNo string, flightID int, seatNo string) (BoardingPass, error)
}
