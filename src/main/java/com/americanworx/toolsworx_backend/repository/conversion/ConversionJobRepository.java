package com.americanworx.toolsworx_backend.repository.conversion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.americanworx.toolsworx_backend.domain.conversion.ConversionJob;

@Repository
public interface ConversionJobRepository extends JpaRepository<ConversionJob, String> {
}
