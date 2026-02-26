package application

import (
	"context"
	"skyroute/internal/domain"
	"time"
)

type Service struct {
	repo domain.FlightRepository
}

func NewService(repo domain.FlightRepository) *Service {
	return &Service{repo: repo}
}

func (s *Service) GetCities(ctx context.Context) ([]domain.City, error) {
	return s.repo.GetCities(ctx)
}

func (s *Service) GetAirports(ctx context.Context) ([]domain.Airport, error) {
	return s.repo.GetAirports(ctx)
}

func (s *Service) GetAirportsByCity(ctx context.Context, cityName string) ([]domain.Airport, error) {
	return s.repo.GetAirportsByCity(ctx, cityName)
}

func (s *Service) GetInboundSchedule(ctx context.Context, airportCode string) ([]domain.InboundFlight, error) {
	return s.repo.GetInboundSchedule(ctx, airportCode)
}

func (s *Service) GetOutboundSchedule(ctx context.Context, airportCode string) ([]domain.OutboundFlight, error) {
	return s.repo.GetOutboundSchedule(ctx, airportCode)
}

func (s *Service) SearchFlights(ctx context.Context, from, to string, date time.Time, class string, maxCons int) ([]domain.FlightSearchResult, error) {
	return s.repo.SearchFlights(ctx, from, to, date, class, maxCons)
}

func (s *Service) CreateBooking(ctx context.Context, req domain.BookingRequest) (domain.BookingResult, error) {
	return s.repo.CreateBooking(ctx, req)
}

func (s *Service) CheckIn(ctx context.Context, ticketNo string, flightID int, seatNo string) (domain.BoardingPass, error) {
	return s.repo.CheckIn(ctx, ticketNo, flightID, seatNo)
}
