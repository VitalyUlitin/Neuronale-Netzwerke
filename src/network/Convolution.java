package network;

import neuron.Function;

import java.util.Random;

public class Convolution {
    private final int inputChannels;
    private final int filterCount;
    private final int kernelSize;
    private final int stride;
    private final int padding;

    private final Function activationFunction;

    private final double[][][][] kernels;

    private final double[] biases;

    private double[][][] lastInput;
    private double[][][] preActivationValues;

    public Convolution(int inputChannels, int filterCount, int kernelSize, int stride, int padding, Function activationFunction) {
        if (inputChannels <= 0 || filterCount <= 0 || kernelSize <= 0 || stride <= 0 || padding <= 0) {
            throw new IllegalArgumentException("Invalid params");
        }
        if (activationFunction == null) {
            throw new IllegalArgumentException("Missing activation function");
        }

        this.inputChannels = inputChannels;
        this.filterCount = filterCount;
        this.kernelSize = kernelSize;
        this.stride = stride;
        this.padding = padding;
        this.activationFunction = activationFunction;

        this.kernels = new double[filterCount][kernelSize][kernelSize][inputChannels];
        this.biases = new double[filterCount];

        initRandomKernels();
    }

    private void initRandomKernels() {
        Random rand = new Random();

        for (int filter = 0; filter < filterCount; filter++) {
            for (int kernelY = 0; kernelY < kernelSize; kernelY++) {
                for (int kernelX = 0; kernelX < kernelSize; kernelX++) {
                    for (int channel = 0; channel < inputChannels; channel++) {
                        kernels[filter][kernelY][kernelX][channel] = rand.nextDouble(-1,1);
                    }
                }
            }
            biases[filter] = 0;
        }
    }

    public double[][][] forward(double[][][] input) {
        validateInput(input);
        lastInput = input;

        int inputHeight = input.length;
        int inputWidth = input[0].length;

        int outputHeight = calculateOutputSize(inputHeight);
        int outputWidth = calculateOutputSize(inputWidth);

        double[][][] output = new double[outputHeight][outputWidth][filterCount];

        preActivationValues = new double[outputHeight][outputWidth][filterCount];

        for (int outputY = 0; outputY < outputHeight; outputY++) {
            for (int outputX = 0; outputX < outputWidth; outputX++) {
                for (int filter = 0; filter < filterCount; filter++) {
                    double sum = biases[filter];

                    int inputStartY = outputY * stride - padding;
                    int inputStartX = outputX * stride - padding;

                    for (int kernelY = 0; kernelY < kernelSize; kernelY++) {
                        for (int kernelX = 0; kernelX < kernelSize; kernelX++) {
                            int inputY = inputStartY + kernelY;
                            int inputX = inputStartX + kernelX;

                            if (inputY < 0 || inputY >= inputHeight || inputX < 0 || inputX >= inputWidth) {
                                continue;
                            }

                            for (int channel = 0; channel < inputChannels; channel++) {
                                sum += input[inputY][inputX][channel] * kernels[filter][kernelY][kernelX][channel];
                            }
                        }
                    }

                    preActivationValues[outputY][outputX][filter] = sum;
                    output[outputY][outputX][filter] = activationFunction.calculate(sum);
                }
            }
        }

        return output;
    }

    private int calculateOutputSize(int inputSize) {
        int n = inputSize - kernelSize + 2 * padding;

        if (n < 0) {
            throw new IllegalArgumentException("Kernel groesser als gepadded input");
        }
        return n / stride + 1;
    }

    private void validateInput(double[][][] input) {
        if (input == null || input.length == 0 || input[0] == null || input[0].length == 0) {
            throw new IllegalArgumentException("Empty Inpt");
        }
        int width = input[0].length;

        for (double[][] doubles : input) {
            if (doubles == null || doubles.length != width) {
                throw new IllegalArgumentException("Inputrows != width");
            }
            for (int x = 0; x < width; x++) {
                if (doubles[x] == null || doubles[x].length != inputChannels) {
                    throw new IllegalArgumentException("Input unexpected channel count");
                }
            }
        }
    }
}
