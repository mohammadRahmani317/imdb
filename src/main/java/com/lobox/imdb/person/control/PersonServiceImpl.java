package com.lobox.imdb.person.control;

import com.lobox.imdb.person.control.dto.PersonImportDto;
import com.lobox.imdb.person.entity.Person;
import com.lobox.imdb.person.entity.repository.PersonRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private static final int BATCH_SIZE = 1_000;

    @Override
    @Transactional
    public void importPersons(List<PersonImportDto> persons) {
        List<Person> batch = new ArrayList<>(BATCH_SIZE);

        persons.forEach(dto -> {
            Person person = PersonImportDto.toPerson(dto);
            batch.add(person);

            if (batch.size() == BATCH_SIZE) {
                saveBatch(batch);
                batch.clear();
            }
        });

        if (!batch.isEmpty()) {
            saveBatch(batch);
        }
    }

    private void saveBatch(List<Person> batch) {
        personRepository.saveAll(batch);
    }

    @Override
    public Map<String, String> checkAliveStatus(Set<String> nconstList) {
        if (nconstList.isEmpty())
            return Collections.emptyMap();

        return personRepository.findAliveNconsts(nconstList)
                .stream()
                .collect(Collectors.toMap(
                        Person::getNconst,
                        Person::getPrimaryName
                ));
    }
}
