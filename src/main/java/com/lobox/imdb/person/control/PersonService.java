package com.lobox.imdb.person.control;

import com.lobox.imdb.person.control.dto.PersonImportDto;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface PersonService {

    void importPersons(List<PersonImportDto> persons);

    Map<String, String> checkAliveStatus(Set<String> nconstList);
}
