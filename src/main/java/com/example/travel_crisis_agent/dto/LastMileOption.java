package com.example.travel_crisis_agent.dto;

public record LastMileOption(String mode,               // "METRO", "RAPIDO_BIKE", "CAB", "BUS", "TRAIN"
                             String provider,           // "Namma Metro", "Rapido", "Uber", "KSRTC", "IRCTC"
                             String routeDetails,       // e.g., "BLR -> Whitefield"
                             int distanceKm,            // <= 300 km
                             int bookingWaitMinutes,    // App matching / ticket queue
                             int pickupWalkMinutes,     // Walk to pickup point + wait
                             int journeyMinutes,        // Actual in-vehicle transit time
                             int dropoffWalkMinutes,    // Walk from station/stop to final address
                             int costInr,               // Estimated fare in INR
                             int comfortScore,          // 1 (basic) to 5 (direct AC door-to-door)
                             boolean isCatchable,       // true if it beats mustArriveBy (or no cutoff is set)
                             String recommendationTag)  // e.g., "Fastest door-to-door", "Best value")
                              {
                                  public int totalDoorToDoorMinutes() {
                                      return bookingWaitMinutes + pickupWalkMinutes + journeyMinutes + dropoffWalkMinutes;
                                  }
                               }
