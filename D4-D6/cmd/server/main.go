package main

import (
	"log"
	"skyroute/internal/application"
	"skyroute/internal/infrastructure/api"
	"skyroute/internal/infrastructure/db"

	"github.com/labstack/echo/v4"
	"github.com/labstack/echo/v4/middleware"
)

func main() {
	repo, err := db.NewRepository("postgres://postgres:password@localhost:5433/demo?sslmode=disable&search_path=bookings")
	if err != nil {
		log.Fatal("db connection failed: ", err)
	}

	svc := application.NewService(repo)
	handler := api.NewHandler(svc)

	e := echo.New()
	e.Use(middleware.Recover())

	api.RegisterHandlers(e, handler)

	log.Fatal(e.Start(":8080"))
}
