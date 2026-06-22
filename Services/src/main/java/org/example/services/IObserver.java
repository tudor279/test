package org.example.services;

import org.example.model.LeaderboardEntryDto;

import java.util.List;

public interface IObserver {

    void onLeaderboardUpdated(List<LeaderboardEntryDto> leaderboard);
}
