package net.tayebi.creditservice.repositories;

import net.tayebi.creditservice.entities.TelegramLink;
import net.tayebi.creditservice.entities.TelegramLinkCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelegramLinkCodeRepository extends JpaRepository<TelegramLinkCode, String> {}
