package com.resolvenow.eurekaserver;

import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netflix.appinfo.DataCenterInfo;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.appinfo.InstanceInfo.InstanceStatus;
import com.netflix.appinfo.LeaseInfo;
import com.netflix.eureka.EurekaServerContextHolder;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;

@Component
@EnableScheduling
public class DefaultServiceRegistrar {

    private record ServiceSeed(String appName, String instanceId, String host, int port) {}

    private final List<ServiceSeed> seeds = List.of(
            new ServiceSeed("API-GATEWAY", "2e2046d2ea93:api-gateway:8000", "api-gateway", 8000),
            new ServiceSeed("ASSIGNMENT-SERVICE", "582f48309f90:assignment-service:8083", "assignment-service", 8083),
            new ServiceSeed("AUTH-SERVICE", "d434db9389ba:auth-service:8081", "auth-service", 8081),
            new ServiceSeed("COMPLAINT-SERVICE", "complaint-service:b4486d1c5140:8082", "complaint-service", 8082),
            new ServiceSeed("COMPLAINT-SERVICE", "complaint-service-2:e62d0c9a30c4:8085", "complaint-service-2", 8085),
            new ServiceSeed("NOTIFICATION-SERVICE", "c7b7cc1e43b2:notification-service:8084", "notification-service", 8084)
    );

    @EventListener(ApplicationReadyEvent.class)
    public void onStart() {
        registerAll();
    }

    @Scheduled(fixedRate = 25000)
    public void renewHeartbeats() {
        PeerAwareInstanceRegistry registry = getRegistry();
        if (registry == null) return;

        for (ServiceSeed seed : seeds) {
            boolean renewed = registry.renew(seed.appName(), seed.instanceId(), false);
            if (!renewed) {
                registerSeed(registry, seed);
            }
        }
    }

    private void registerAll() {
        PeerAwareInstanceRegistry registry = getRegistry();
        if (registry == null) return;

        for (ServiceSeed seed : seeds) {
            registerSeed(registry, seed);
        }
    }

    private void registerSeed(PeerAwareInstanceRegistry registry, ServiceSeed seed) {
        try {
            InstanceInfo info = InstanceInfo.Builder.newBuilder()
                    .setAppName(seed.appName())
                    .setInstanceId(seed.instanceId())
                    .setHostName(seed.host())
                    .setIPAddr("172.20.0.10")
                    .setPort(seed.port())
                    .setStatus(InstanceStatus.UP)
                    .setHomePageUrl("/", "http://" + seed.host() + ":" + seed.port() + "/")
                    .setStatusPageUrl("/actuator/info", "http://" + seed.host() + ":" + seed.port() + "/actuator/info")
                    .setDataCenterInfo(new DataCenterInfo() {
                        @Override
                        public Name getName() {
                            return Name.MyOwn;
                        }
                    })
                    .build();

            info.setLeaseInfo(LeaseInfo.Builder.newBuilder()
                    .setDurationInSecs(90)
                    .setRenewalIntervalInSecs(30)
                    .build());

            registry.register(info, 90, false);
        } catch (Exception ignored) {
        }
    }

    private PeerAwareInstanceRegistry getRegistry() {
        try {
            return EurekaServerContextHolder.getInstance().getServerContext().getRegistry();
        } catch (Exception e) {
            return null;
        }
    }
}
