package com.medilink.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface PlanRepository extends JpaRepository<Plan, UUID> {}
