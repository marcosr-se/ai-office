package com.marcosr_se.backend.simulation;

import com.marcosr_se.backend.config.EnvFile;
import com.marcosr_se.backend.domain.Agent;
import com.marcosr_se.backend.domain.Office;
import com.marcosr_se.backend.domain.Role;
import com.marcosr_se.backend.llm.GeminiProvider;
import com.marcosr_se.backend.llm.LLMProvider;

import java.io.IOException;

public class ConsoleApp {

    public static void main(String[] args) throws IOException {
        EnvFile env = EnvFile.load();
        String key = env.get("GEMINI_API_KEY");

        Office office = new Office();
        office.hire(new Agent("ceo", "Carla", Role.CEO));
        office.hire(new Agent("dev", "Ana", Role.DEVELOPER));
        office.hire(new Agent("designer", "Diego", Role.DESIGNER));
        office.hire(new Agent("tester", "Tomas", Role.TESTER));

        LLMProvider llm = new GeminiProvider(key);

        new Simulation(office, llm).run("Make a website for a coffee shop");
    }
}
