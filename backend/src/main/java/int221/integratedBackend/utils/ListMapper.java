package int221.integratedBackend.utils;


import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ListMapper {

    private final ModelMapper modelMapper;

    public <S, T> List<T> mapList(List<S> sourceList, Class<T> destinationType, BiConsumer<S, T> afterMap) {
        return sourceList.stream()
                .map(sourceItem -> {
                    T mapped = modelMapper.map(sourceItem, destinationType);
                    afterMap.accept(sourceItem, mapped);
                    return mapped;
                })
                .collect(Collectors.toList());
    }
    public <S, T> List<T> mapList(List<S> sourceList, Class<T> destinationType) {
        return sourceList.stream()
                .map(sourceItem -> modelMapper.map(sourceItem, destinationType))
                .collect(Collectors.toList());
    }
}
