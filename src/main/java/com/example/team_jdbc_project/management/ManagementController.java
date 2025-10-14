package com.example.team_jdbc_project.management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/management")
public class ManagementController {

    @Autowired
    private CacheManager cacheManager;

    @PostMapping("/clear-caches")
    public ResponseEntity<String> clearCaches() {
        if (cacheManager != null) {
            cacheManager.getCacheNames()
                    .forEach(cacheName -> {
                        var cache = cacheManager.getCache(cacheName);
                        if (cache != null) {
                            cache.clear();
                        }
                    });
            return ResponseEntity.ok("All caches cleared successfully");
        }
        return ResponseEntity.ok("No caches to clear");
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getServiceInfo() {
        String name = "Team JDBC Project";
        String version = getClass().getPackage().getImplementationVersion();

        if (version == null) {
            version = "1.0.0"; // fallback version
        }

        return ResponseEntity.ok(Map.of(
                "name", name,
                "version", version
        ));
    }
}